package fr.akiramc.uhc.nametag;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.event.ServerTickEvent;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.role.health.HealthType;
import fr.akiramc.uhc.nametag.impl.DefaultNameTagAdapter;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.utils.hologram.HologramUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.v1_8_R3.EntityArmorStand;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffectType;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
public class EngineEffectNameTagHandler implements EffectNameTagHandler, Listener {
    private final GameEngine gameEngine;

    private final Map<UUID, EffectNameTagData> nameTagData = new ConcurrentHashMap<>();
    private final Object fakeEntitiesLock = new Object();
    private EffectNameTagAdapter effectNameTagAdapter;

    public EngineEffectNameTagHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        this.setNameTagAdapter(new DefaultNameTagAdapter(gameEngine));

        Bukkit.getPluginManager().registerEvents(this, gameEngine);
    }

    @Override
    public void setNameTagAdapter(EffectNameTagAdapter adapter) {
        this.effectNameTagAdapter = adapter;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onServerTick(ServerTickEvent event) {
        BukkitAPI.getExecutorService().execute(() -> {
            try {
                this.tick();
            } catch (Exception e) {
                System.err.println("Error while ticking effect name tag handler see stacktrace below:");
                e.printStackTrace();
            }
        });
    }

    public void tick() {
        if (this.effectNameTagAdapter == null) {
            return;
        }

        synchronized (fakeEntitiesLock) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                EffectNameTagData data = this.nameTagData.get(player.getUniqueId());
                Collection<BufferedEffectNameTag> bufferedEffectNameTags = this.effectNameTagAdapter.getPlate(player);

                GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
                if (!profile.isAlive()) {
                    if (data != null) {
                        data.getPlayers().values().forEach(entityArmorStand -> HologramUtils.deleteHologram(entityArmorStand, player));
                        data.getPlayers().clear();
                    }
                    continue;
                }

                if (data != null) {
                    synchronized (fakeEntitiesLock) {
                        Map<UUID, EntityArmorStand> players = data.getPlayers();
                        Iterator<Map.Entry<UUID, EntityArmorStand>> iterator = players.entrySet().iterator();
                        while (iterator.hasNext()) {
                            Map.Entry<UUID, EntityArmorStand> entry = iterator.next();

                            UUID uuid = entry.getKey();
                            EntityArmorStand hologram = entry.getValue();

                            Player target = Bukkit.getPlayer(uuid);
                            Optional<BufferedEffectNameTag> foundNameTag = bufferedEffectNameTags.stream().filter(bufferedEffectNameTag ->
                                    bufferedEffectNameTag.getOtherPlayer().equals(target)).findFirst();
                            boolean ignoreSneaking = foundNameTag.isPresent() && foundNameTag.get().isIgnoreSneaking();
                            if (target == null || isInvalid(player, target, ignoreSneaking)) {
                                HologramUtils.deleteHologram(hologram, player);
                                iterator.remove();
                                continue;
                            }

                            double distance = player.getWorld().equals(target.getWorld()) ?
                                    player.getLocation().distance(target.getLocation()) : Double.MAX_VALUE;
                            if (distance >= 20) {
                                HologramUtils.deleteHologram(hologram, player);
                                iterator.remove();
                                continue;
                            }

                            if (foundNameTag.isEmpty()) {
                                HologramUtils.deleteHologram(hologram, player);
                                iterator.remove();
                                continue;
                            }

                            BufferedEffectNameTag bufferedEffectNameTag = foundNameTag.get();
                            String text = bufferedEffectNameTag.getText();
                            if (text == null || text.isEmpty()) {
                                HologramUtils.deleteHologram(hologram, player);
                                iterator.remove();
                                continue;
                            }

                            HealthType healthType = profile.getRole().getShowHealthType();
                            boolean health = healthType != null && healthType != HealthType.NONE;
                            double height = !health ? 2.1 : 2.35;
                            HologramUtils.renameHologram(player, hologram, text);
                            HologramUtils.teleportEntity(player, target.getLocation().add(0, height, 0), hologram);
                        }
                    }
                }

                for (BufferedEffectNameTag bufferedEffectNameTag : bufferedEffectNameTags) {
                    if (bufferedEffectNameTag.getText() == null || bufferedEffectNameTag.getText().isEmpty()) {
                        continue;
                    }

                    Player target = bufferedEffectNameTag.getOtherPlayer();
                    double distance = player.getWorld().equals(target.getWorld()) ?
                            player.getLocation().distance(target.getLocation()) : Double.MAX_VALUE;

                    if (target.equals(player)) {
                        continue;
                    }

                    if (data != null && data.getPlayers().containsKey(target.getUniqueId())) {
                        continue;
                    }

                    if (distance >= 20 || isInvalid(player, target, bufferedEffectNameTag.isIgnoreSneaking())) {
                        continue;
                    }

                    EntityArmorStand entityArmorStand = HologramUtils.sendHologram(player, target.getLocation().add(0, 2.1, 0),
                            bufferedEffectNameTag.getText());
                    if (data == null) {
                        data = new EffectNameTagData(new HashMap<>());
                        this.nameTagData.put(player.getUniqueId(), data);
                    }

                    data.getPlayers().put(target.getUniqueId(), entityArmorStand);
                }
            }
        }
    }

    private boolean isInvalid(Player player, Player target, boolean ignoreSneaking) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(target);

        boolean returnValue = target == null || target.hasPotionEffect(PotionEffectType.INVISIBILITY) || !target.isOnline() || target.isDead()
                || !player.canSee(target) || !profile.isAlive() || target.getGameMode() != GameMode.SURVIVAL;
        if (returnValue) {
            return true;
        }

        if (target.isSneaking()) {
            return !ignoreSneaking;
        }
        return false;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        synchronized (fakeEntitiesLock) {
            Player player = event.getPlayer();
            EffectNameTagData data = this.nameTagData.get(player.getUniqueId());
            if (data != null) {
                Iterator<EntityArmorStand> iterator = data.getPlayers().values().iterator();
                while (iterator.hasNext()) {
                    EntityArmorStand value = iterator.next();
                    HologramUtils.deleteHologram(value, player);
                    iterator.remove();
                }
            }
        }
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
            synchronized (fakeEntitiesLock) {
                EffectNameTagData data = this.nameTagData.get(player.getUniqueId());
                if (data != null) {
                    Iterator<EntityArmorStand> iterator = data.getPlayers().values().iterator();
                    while (iterator.hasNext()) {
                        EntityArmorStand value = iterator.next();
                        HologramUtils.deleteHologram(value, player);
                        iterator.remove();
                    }
                }
            }
        }, 1);
    }
}
