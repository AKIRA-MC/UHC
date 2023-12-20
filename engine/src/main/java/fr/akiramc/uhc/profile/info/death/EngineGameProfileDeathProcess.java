package fr.akiramc.uhc.profile.info.death;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.events.game.list.player.list.GameDeathPlayerEvent;
import fr.akiramc.uhc.events.game.list.player.list.GameRespawnPlayerEvent;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.utils.GlobalUtils;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import javax.annotation.Nullable;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

@Getter
@Setter
public class EngineGameProfileDeathProcess implements GameProfileDeathProcess {
    private final static SecureRandom RANDOM = new SecureRandom();

    private final GameProfile profile;
    private final Player killer;
    private final Location deathLocation;
    private ItemStack[] inventory;
    private ItemStack[] armor;

    private int announceAfter;
    private Consumer<GameProfile> endAction;

    private boolean respawned;

    public EngineGameProfileDeathProcess(GameProfile profile, Player killer, Location deathLocation, ItemStack[] inventory, ItemStack[] armor) {
        this.profile = profile;
        this.killer = killer;
        this.deathLocation = deathLocation;
        this.inventory = inventory;
        this.armor = armor;
    }

    public static List<ItemStack> removePowers(Role role, List<ItemStack> stack) {
        if (role != null && role.getPowers() != null) {
            for (Power power : role.getPowers()) {
                if (!(power instanceof ItemPower itemPower))
                    continue;

                stack.removeIf(itemStack -> itemStack != null && itemStack.isSimilar(itemPower.getItemStack()));
            }
        }
        return stack;
    }

    public static void dropStuff(ItemStack[] inventory, ItemStack[] armor, Location location) {
        for (ItemStack content : inventory) {
            if (content == null || content.getType() == Material.AIR)
                continue;
            location.getWorld().dropItemNaturally(location, content);
        }
        for (ItemStack content : armor) {
            if (content == null || content.getType() == Material.AIR)
                continue;
            location.getWorld().dropItemNaturally(location, content);
        }
    }

    public void start() {
        Player player = getProfile().getPlayer();

        if (player == null) {
            if (endAction != null) {
                endAction.accept(getProfile());
            }
            end();
            return;
        }

        player.teleport(GameAPI.getGameHandler().getLobbyLocation());
        player.sendMessage(CC.prefix("§fVous êtes §cmort §fmais avez une chance d'être §aressuscité§f."));
        player.sendMessage(CC.prefix("Ne vous déconnectez pas."));

        new BukkitRunnable() {
            @Override
            public void run() {
                if (respawned) {
                    if (endAction != null) {
                        endAction.accept(getProfile());
                    }
                    return;
                }

                if (Timers.PVP.isLoading()) {
                    respawn(null);
                    Bukkit.broadcastMessage(CC.prefix("§a" + player.getName() + " §fa été ressuscité§e automatiquement§f."));
                    return;
                }
                end();
            }
        }.runTaskLater(GameAPI.getPlugin(), 10 * 20);
    }

    public void respawn(@Nullable Location toRespawn) {
        if (toRespawn == null) {
            int x = (int) (RANDOM.nextDouble() * (GameAPI.getWorldHandler().getGameWorld().getWorldBorder().getSize() / 2));
            int z = (int) (RANDOM.nextDouble() * (GameAPI.getWorldHandler().getGameWorld().getWorldBorder().getSize() / 2));

            Block block = GameAPI.getWorldHandler().getGameWorld().getBlockAt(x, 50, z);
            int y = GlobalUtils.getHighestBlockYAt(block);
            toRespawn = new Location(GameAPI.getWorldHandler().getGameWorld(), x, y, z);
        }

        Player player = getProfile().getPlayer();
        if (player == null) {
            end();
            return;
        }

        Location finalToRespawn = toRespawn;
        Bukkit.getScheduler().runTaskLater(GameAPI.getPlugin(), () -> {
            this.respawned = true;
            player.teleport(finalToRespawn);
            player.setHealth(player.getMaxHealth());
            profile.setDeathProcess(null);

            Bukkit.getPluginManager().callEvent(new GameRespawnPlayerEvent(this.profile.getPlayer(), this.profile, finalToRespawn));
        }, 10);
    }

    public void end() {
        profile.setDeathProcess(null);

        Module module = GameAPI.getModuleHandler().getCurrentModule();
        try {
            Bukkit.getPluginManager().callEvent(new GameDeathPlayerEvent(this, this.deathLocation,
                    this.profile.getPlayer(), this.profile, killer, false));
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.profile.handleDeath(killer);

        inventory = removePowers(profile.getRole(), new ArrayList<>(Arrays.asList(this.inventory))).toArray(new ItemStack[0]);
        if (module.shouldDropDeathStuff()) {
            dropStuff(inventory, armor, deathLocation);
        }

        this.profile.clearInventory();

        Bukkit.getScheduler().runTaskLater(GameAPI.getPlugin(), () -> {
            profile.setSpectator();

            Player player = this.profile.getPlayer();
            if (player != null) {
                player.teleport(this.getDeathLocation());
            }
        }, 2);
    }
}
