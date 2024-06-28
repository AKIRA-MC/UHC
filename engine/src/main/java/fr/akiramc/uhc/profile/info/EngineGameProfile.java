package fr.akiramc.uhc.profile.info;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.player.PlayerManager;
import com.github.retrooper.packetevents.protocol.player.TextureProperty;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo;
import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.module.staffmod.StaffModModule;
import fr.akiramc.bukkit.scheduler.ActionRunnable;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.statistics.StatisticData;
import fr.akiramc.shared.statistics.defaults.RoleStatisticData;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.GameAddHealthPlayerEvent;
import fr.akiramc.uhc.events.game.list.player.list.GameFireTicksPlayerEvent;
import fr.akiramc.uhc.events.game.list.player.list.GameStunPlayerEvent;
import fr.akiramc.uhc.item.Item;
import fr.akiramc.uhc.minigame.DuelRequest;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.color.EngineProfileColor;
import fr.akiramc.uhc.profile.info.color.ProfileColor;
import fr.akiramc.uhc.profile.info.death.EngineProfileDeath;
import fr.akiramc.uhc.profile.info.death.ProfileDeath;
import fr.akiramc.uhc.profile.info.fight.EngineProfileFight;
import fr.akiramc.uhc.profile.info.fight.ProfileFight;
import fr.akiramc.uhc.profile.info.plate.ProfilePlate;
import fr.akiramc.uhc.utils.GlobalUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.lang.reflect.Field;
import java.util.*;

@Getter
@Setter
public class EngineGameProfile implements GameProfile {
    private final GameEngine gameEngine;

    private final UUID uniqueId;
    private String name;

    private final UUID randomId = UUID.randomUUID();

    private final List<UUID> recentlyDamagedPlayers = new ArrayList<>();
    private final List<GameProfile> killedPlayers = new ArrayList<>();
    private final List<DuelRequest> duelRequests = new ArrayList<>();
    private final Map<EntityDamageEvent.DamageCause, Integer> invulnerability = new HashMap<>();

    private final ProfileFight fight;
    private final ProfileColor color;

    private Role role;
    private Camp camp;
    private Camp originalCamp;

    private boolean soloButInCamp = false;
    private int stunTask = -1;

    private boolean cantHit = false;
    private boolean powerDisabled = false;
    private boolean hideDeadPlayers = true;
    private boolean ignoreResistance = true;

    private int offlineRemainingTime = 15 * 60;
    private long deathTime = -1L;

    private int kills = 0;
    private int assists = 0;
    private int minedDiamonds = 0;
    private int minedGold = 0;
    private int minedIron = 0;

    private QuickRoleInfo forcedRole = null;

    private GameProfile killer = null;

    private ItemStack[] deathInventory = null;
    private ItemStack[] deathArmor = null;
    private Location deathLocation = null;

    private ProfileDeath deathProcess;
    private ProfilePlate plate;

    private Object data;

    private boolean npc = false;

    private final List<GameProfile> hiddenNametags = new ArrayList<>();

    private boolean obfuscatedDeath = false;

    public EngineGameProfile(GameEngine gameEngine, String name, UUID uniqueId) {
        this.gameEngine = gameEngine;
        this.name = name;
        this.uniqueId = uniqueId;

        this.fight = new EngineProfileFight(gameEngine, this);
        this.color = new EngineProfileColor(gameEngine, this);
    }

    public EngineGameProfile(GameEngine gameEngine, Player player) {
        this(gameEngine, player.getName(), player.getUniqueId());

        WorldServer worldServer = MinecraftServer.getServer().getWorldServer(0);
        com.mojang.authlib.GameProfile gameProfile = new com.mojang.authlib.GameProfile(UUID.randomUUID(), player.getName());

        EntityPlayer realEntityPlayer = ((CraftPlayer) player).getHandle();
        realEntityPlayer.getProfile().getProperties().entries().forEach(entry ->
                gameProfile.getProperties().put(entry.getKey(), entry.getValue()));
    }

    @Override
    public UUID getDisplayUniqueId() {
        Profile profile = API.getProfileHandler().getProfile(this.uniqueId);

        if (profile == null || !profile.getDisguise().isDisguised()) {
            return this.uniqueId;
        }

        return profile.getDisguise().getUniqueId();
    }

    public void teleportToLobby() {
        Location lobby = gameEngine.getGameHandler().getLobbyLocation();
        Player player = getPlayer();

        if (player == null)
            return;

        player.teleport(lobby);
    }

    public void clearInventory() {
        Player player = getPlayer();

        if (player == null)
            return;

        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.getActivePotionEffects().stream().map(PotionEffect::getType).forEach(player::removePotionEffect);
        player.setMaxHealth(20);
        player.setWalkSpeed(0.2F);
        player.setHealth(20);
        player.setSaturation(20);
        player.setFoodLevel(20);
        player.setExp(0);
        player.setLevel(0);
        player.setGameMode(GameMode.SURVIVAL);
    }

    public void refreshHotbar() {
        this.refreshHotbar(false, GameMode.ADVENTURE);
    }

    public void refreshHotbar(boolean staff, GameMode gameMode) {
        Player player = getPlayer();

        if (player == null)
            return;
        UUID inventoryEditor = gameEngine.getGameHandler().getGameConfiguration().getInventories().getInventoryEditor();
        if (inventoryEditor != null && inventoryEditor.equals(this.uniqueId)) {
            gameEngine.getGameHandler().getGameConfiguration().getInventories().setInventoryEditor(null);
        }

        this.clearInventory();
        player.setGameMode(gameMode);
        gameEngine.getItemHandler().getItems().forEach(lobbyItem -> {
            if (!((lobbyItem.isOnlyHost() && !this.hasHostAccess()) || (lobbyItem.isStaff() && !staff) || lobbyItem.isSpectator())) {
                player.getInventory().setItem(lobbyItem.getSlot(), lobbyItem.getItemStack());
            }
        });
    }

    @Override
    public void setSpectator() {
        this.setSpectator(false);
    }

    @Override
    public void setSpectator(boolean staff) {
        Player player = getPlayer();
        if (player == null) {
            return;
        }

        this.clearInventory();

        gameEngine.getGameHandler().getPlayers().remove(this.uniqueId);
        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlight(true);
        player.setFlying(true);

        Bukkit.getOnlinePlayers().forEach(target -> target.hidePlayer(player));
        if (!staff) {
            Bukkit.getOnlinePlayers().forEach(this::sendFakeSpectatorProfileFor);
        }

        for (Item item : gameEngine.getItemHandler().getItems()) {
            if (item.isDisabledInStaffMode() && staff) {
                continue;
            }

            if ((item.isStaff() && staff) || item.isSpectator()) {
                player.getInventory().setItem(item.getSlot(), item.getItemStack());
            }
        }

        if (staff) {
            Apollo.getPlayerManager().getPlayer(player.getUniqueId()).ifPresent(apolloPlayer -> {
                StaffModModule staffModule = Apollo.getModuleManager().getModule(StaffModModule.class);
                staffModule.enableAllStaffMods(apolloPlayer);
            });
        }

        player.teleport(new Location(gameEngine.getWorldHandler().getGameWorld(), 0, 100, 0));
    }

    @Override
    public Player getPlayer() {
        return Bukkit.getPlayer(this.uniqueId);
    }

    @Override
    public boolean isMainHost() {
        UUID host = gameEngine.getGameHandler().getHost();

        return host != null && host.equals(this.uniqueId);
    }

    @Override
    public boolean hasHostAccess() {
        return isMainHost() || gameEngine.getGameHandler().getCoHosts().contains(this.uniqueId);
    }

    @Override
    public void sendFakeSpectatorProfileFor(Player target) {
        String name = this.role == null ? "§f§o" + this.name : "§f☠ " + this.name + " §7§o[" + this.role.getName() + "]";
        Profile profile = API.getProfileHandler().getProfile(this.getUniqueId());

        Component displayName = LegacyComponentSerializer.legacyAmpersand().deserialize(name);
        WrapperPlayServerPlayerInfo.PlayerData addData = new WrapperPlayServerPlayerInfo.PlayerData(displayName,
                new UserProfile(target.getUniqueId().equals(this.uniqueId) ? this.randomId : this.getDisplayUniqueId(), this.name, List.of(
                        new TextureProperty("textures", profile.getDisplayTextureValue(), profile.getDisplayTextureSignature())
                )), com.github.retrooper.packetevents.protocol.player.GameMode.SPECTATOR, 10);

        WrapperPlayServerPlayerInfo addPacket = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.ADD_PLAYER, addData);

        PlayerManager playerManager = PacketEvents.getAPI().getPlayerManager();
        deleteFakeSpectatorProfileFor(target);
        playerManager.sendPacket(target, addPacket);
    }

    @Override
    public void deleteFakeSpectatorProfileFor(Player target) {
        Profile profile = API.getProfileHandler().getProfile(this.getUniqueId());

        WrapperPlayServerPlayerInfo.PlayerData firstData = new WrapperPlayServerPlayerInfo.PlayerData(null,
                new UserProfile(this.getDisplayUniqueId(), this.name, List.of(
                        new TextureProperty("textures", profile.getTextureValue(), profile.getTextureSignature())
                )), com.github.retrooper.packetevents.protocol.player.GameMode.SPECTATOR, 10);
        WrapperPlayServerPlayerInfo.PlayerData secondData = new WrapperPlayServerPlayerInfo.PlayerData(null,
                new UserProfile(this.getUniqueId(), this.name, List.of(
                        new TextureProperty("textures", profile.getTextureValue(), profile.getTextureSignature())
                )), com.github.retrooper.packetevents.protocol.player.GameMode.SPECTATOR, 10);
        WrapperPlayServerPlayerInfo.PlayerData thirdData = new WrapperPlayServerPlayerInfo.PlayerData(null,
                new UserProfile(this.randomId, this.name, List.of(
                        new TextureProperty("textures", profile.getTextureValue(), profile.getTextureSignature())
                )), com.github.retrooper.packetevents.protocol.player.GameMode.SPECTATOR, 10);

        WrapperPlayServerPlayerInfo firstRemovePacket = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.REMOVE_PLAYER, firstData);
        WrapperPlayServerPlayerInfo secondRemovePacket = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.REMOVE_PLAYER, secondData);
        WrapperPlayServerPlayerInfo thirdRemovePacket = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.REMOVE_PLAYER, thirdData);

        PlayerManager playerManager = PacketEvents.getAPI().getPlayerManager();
        playerManager.sendPacket(target, firstRemovePacket);
        playerManager.sendPacket(target, secondRemovePacket);

        if (target.getUniqueId().equals(this.uniqueId)) {
            playerManager.sendPacket(target, thirdRemovePacket);
        }
    }

    @Override
    public void showRealProfileFor(Player target) {
        Profile profile = API.getProfileHandler().getProfile(this.getUniqueId());
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        WrapperPlayServerPlayerInfo.PlayerData addData = new WrapperPlayServerPlayerInfo.PlayerData(null,
                new UserProfile(this.getUniqueId(), this.name, List.of(
                        new TextureProperty("textures", profile.getDisplayTextureValue(), profile.getDisplayTextureSignature())
                )), com.github.retrooper.packetevents.protocol.player.GameMode.valueOf(player.getGameMode().name()), 10);

        WrapperPlayServerPlayerInfo addPacket = new WrapperPlayServerPlayerInfo(WrapperPlayServerPlayerInfo.Action.ADD_PLAYER, addData);

        PlayerManager playerManager = PacketEvents.getAPI().getPlayerManager();
        playerManager.sendPacket(target, addPacket);
    }

    @Override
    public void handleDeath(Player killer, boolean disconnect, int announceAfter) {
        Module module = gameEngine.getModuleHandler().getCurrentModule();

        Bukkit.getScheduler().cancelTask(this.stunTask);
        this.stunTask = -1;

        gameEngine.getGameHandler().getPlayers().remove(this.uniqueId);

        this.deathTime = System.currentTimeMillis();

        if (module.isAnnounceDeath() || disconnect) {
            this.sendDeathMessage(disconnect, announceAfter);
            Bukkit.getOnlinePlayers().forEach(player -> player.playSound(player.getLocation(), Sound.WITHER_DEATH, 0.5f, 1f));

            if (disconnect && role != null) {
                ItemStack[] deathInventory = this.getDeathInventory();
                ItemStack[] deathArmor = this.getDeathArmor();
                Location deathLocation = this.getDeathLocation();

                if (deathInventory != null && deathArmor != null && deathLocation != null) {
                    List<ItemStack> handledInventory = EngineProfileDeath.removePowers(this.role,
                            new ArrayList<>(Arrays.asList(deathInventory)));
                    List<ItemStack> handledArmor = EngineProfileDeath.removePowers(this.role,
                            new ArrayList<>(Arrays.asList(deathArmor)));

                    EngineProfileDeath.dropStuff(handledInventory.toArray(new ItemStack[0]),
                            handledArmor.toArray(new ItemStack[0]), deathLocation);
                }
            }
        }

        gameEngine.getGameHandler().getWinHandler().attemptWin();
    }

    @Override
    public void handleDeath(Player killer, boolean disconnect) {
        this.handleDeath(killer, disconnect, 0);
    }

    @Override
    public void handleDeath(Player killer) {
        this.handleDeath(killer, false);
    }

    @Override
    public void sendDeathMessage(Player reader, boolean disconnect, int announceAfter) {
        String disconnectDeath = disconnect ? " §c§ode déconnexion..." : "";
        List<String> messages = new ArrayList<>();

        String campDisplay = this.camp == null ? "§6" : this.camp.getColor().toString();
        messages.add("§8§m+----------------------------------------+");
        messages.add(" §8» §f§l" + this.name + " §7est mort." + disconnectDeath);
        if (this.role != null) {
            if (obfuscatedDeath) {
                campDisplay = "§6§kFauxrole";
            }

            messages.add(" §8» §7Il était: " + campDisplay + this.role.getName() + "§7.");
        }
        messages.add("§8§m+----------------------------------------+");

        Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
            if (!reader.isOnline() || !reader.isValid()) {
                return;
            }

            for (String message : messages) {
                reader.sendMessage(message);
            }
        }, announceAfter * 20L);
    }

    @Override
    public void sendDeathMessage(boolean disconnect, int announceAfter) {
        Bukkit.getOnlinePlayers().forEach(player -> this.sendDeathMessage(player, disconnect, announceAfter));
    }

    @Override
    public boolean isAlive() {
        return npc || gameEngine.getGameHandler().getPlayers().contains(this.uniqueId);
    }

    @Override
    public void removeHealth(float health) {
        removeHealth(health, EntityDamageEvent.DamageCause.CUSTOM);
    }

    @Override
    public void removeHealth(float health, EntityDamageEvent.DamageCause cause) {
        Player player = this.getPlayer();
        if (player == null || player.getHealth() <= 0) {
            return;
        }

        EntityDamageEvent entityDamageEvent = new EntityDamageEvent(player, cause, health);
        player.setLastDamageCause(entityDamageEvent);
        Bukkit.getPluginManager().callEvent(entityDamageEvent);
        if (entityDamageEvent.isCancelled()) {
            return;
        }

        float absorption = ((CraftPlayer) player).getHandle().getAbsorptionHearts();
        if (absorption - health > 0) {
            ((CraftPlayer) player).getHandle().setAbsorptionHearts(absorption - health);
            player.damage(0.00001);
            return;
        } else {
            ((CraftPlayer) player).getHandle().setAbsorptionHearts(0);
            health -= absorption;
        }

        if (player.getHealth() - health <= 0) {
            player.setHealth(0);
        } else {
            player.setHealth(player.getHealth() - health);
            player.damage(0.00001);
        }
    }

    @Override
    public double getHealth() {
        Player player = this.getPlayer();
        if (player == null)
            return 0;

        float absorption = ((CraftPlayer) player).getHandle().getAbsorptionHearts();
        return player.getHealth() + absorption;
    }

    @Override
    public void addHealth(float health) {
        addHealth(health, false);
    }

    @Override
    public void addHealth(float health, boolean bypassEvent) {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        if (!bypassEvent) {
            GameAddHealthPlayerEvent event = new GameAddHealthPlayerEvent(player, this, health);
            Bukkit.getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return;
            }
        }

        double playerHealth = player.getHealth();
        player.setHealth(Math.min(playerHealth + health, player.getMaxHealth()));
    }

    @Override
    public float getAbsorptionHearts() {
        Player player = this.getPlayer();
        if (player == null)
            return 0;

        return ((CraftPlayer) player).getHandle().getAbsorptionHearts();
    }

    @Override
    public void setAbsorptionHearts(float health) {
        Player player = this.getPlayer();
        if (player == null)
            return;

        ((CraftPlayer) player).getHandle().setAbsorptionHearts(health);
    }

    @Override
    public void addAbsorptionHearts(float health) {
        Player player = this.getPlayer();
        if (player == null)
            return;

        ((CraftPlayer) player).getHandle().setAbsorptionHearts(((CraftPlayer) player).getHandle().getAbsorptionHearts() + health);
    }

    @Override
    public void addDamageInvulnerability(EntityDamageEvent.DamageCause cause, long ticks) {
        if (this.invulnerability.containsKey(cause)) {
            Bukkit.getScheduler().cancelTask(this.invulnerability.get(cause));
        }

        BukkitTask task = Bukkit.getScheduler().runTaskLater(gameEngine, () -> this.invulnerability.remove(cause), ticks);
        this.invulnerability.put(cause, task.getTaskId());
    }

    @Override
    public void addDamageInvulnerability(EntityDamageEvent.DamageCause cause, int seconds) {
        addDamageInvulnerability(cause, seconds * 20L);
    }

    @Override
    public void removeDamageAbility(int seconds) {
        this.cantHit = true;

        Bukkit.getScheduler().runTaskLater(gameEngine, () -> this.cantHit = false, seconds * 20L);
    }

    @Override
    public void setPowerDisabled(boolean powerDisabled) {
        this.powerDisabled = powerDisabled;
    }

    @Override
    public boolean isStunned() {
        return this.stunTask != -1;
    }

    @Override
    public void setStun(long ticks, boolean stun) {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        if (!stun) {
            SitUtil.sit(player, false);

            if (stunTask != -1) {
                Bukkit.getScheduler().cancelTask(stunTask);
                stunTask = -1;
            }
        } else {
            GameStunPlayerEvent event = new GameStunPlayerEvent(player, this);
            Bukkit.getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return;
            }

            if (stunTask != -1) {
                Bukkit.getScheduler().cancelTask(stunTask);
                stunTask = -1;
            }

            SitUtil.sit(player, true);
            this.stunTask = new BukkitRunnable() {
                private long timer = ticks;

                @Override
                public void run() {
                    if (timer == 0) {
                        //player.teleport(player.getLocation().clone().add(0, -0.34, 0));
                        SitUtil.sit(player, false);

                        stunTask = -1;
                        cancel();
                        return;
                    }

                    Title.sendTitle(player, 0, 5, 0, "", "§7§oVous êtes immobilisé");
                    timer--;
                }
            }.runTaskTimer(gameEngine, 0, 1).getTaskId();
        }
    }

    @Override
    public void removeMaxHealth(float health) {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        if (player.getMaxHealth() - health <= 0) {
            player.setMaxHealth(1);
        } else {
            player.setMaxHealth(player.getMaxHealth() - health);
        }
    }

    @Override
    public void addMaxHealth(float health) {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        if (player.getMaxHealth() + health >= 2048) {
            player.setMaxHealth(2048);
        } else {
            player.setMaxHealth(player.getMaxHealth() + health);
        }
    }

    @Override
    public void setFireTicks(int ticks, boolean overrideWater) {
        GameFireTicksPlayerEvent event = new GameFireTicksPlayerEvent(this.getPlayer(), this, ticks);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }

        new Scheduler.Builder().asTimerTask(20).asTask(new ActionRunnable() {
            private int timer = ticks;

            @Override
            public void run() {
                Player player = getPlayer();
                if (player == null || !player.isOnline()) {
                    cancel();
                    return;
                }

                if (player.hasPotionEffect(PotionEffectType.FIRE_RESISTANCE)) {
                    player.setFireTicks(0);
                    cancel();
                    return;
                }

                if (timer <= 0) {
                    player.setFireTicks(0);
                    cancel();
                    return;
                }

                Material type = player.getLocation().getBlock().getType();
                boolean isInWater = type == Material.WATER || type == Material.STATIONARY_WATER;
                if (isInWater && overrideWater) {
                    player.damage(1);
                } else {
                    player.setFireTicks(20);
                }
                timer -= 20;
            }
        }).run();
    }

    @Override
    public void shuffleHotbar() {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        ItemStack[] items = player.getInventory().getContents();
        ItemStack[] hotbar = new ItemStack[9];
        System.arraycopy(items, 0, hotbar, 0, 9);

        List<ItemStack> list = Arrays.asList(hotbar);
        Collections.shuffle(list);

        for (int i = 0; i < 9; i++) {
            items[i] = list.get(i);
        }

        player.getInventory().setContents(items);
        player.updateInventory();
    }

    @Override
    @SneakyThrows
    public void setExperienceCooldown(float cooldown) {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        CraftPlayer craft = (CraftPlayer) this.getPlayer();
        EntityPlayer entity = craft.getHandle();

        Field field = entity.getClass().getDeclaredField("bL");
        field.setAccessible(true);

        field.setFloat(entity, cooldown);
    }

    @Override
    public String getArrowString(Location location) {
        return this.getArrowString(location, true, true);
    }

    @Override
    public String getArrowString(Location location, boolean sameYAsPlayer, boolean showDistance) {
        Player player = this.getPlayer();
        if (player == null) {
            return "Offline";
        }

        int distance;
        String arrow;
        if (!player.getWorld().equals(location.getWorld())) {
            distance = 0;
            arrow = "•";
        } else {
            if (sameYAsPlayer) {
                location.setY(player.getLocation().getY());
            }

            distance = (int) location.distance(player.getLocation());
            arrow = GlobalUtils.getArrow(player.getLocation().clone(), location);
        }
        if (showDistance) {
            return distance + "m " + arrow;
        }

        return arrow;
    }

    @Override
    public Collection<UUID> getRecentlyDamagedPlayers() {
        return Collections.unmodifiableCollection(recentlyDamagedPlayers);
    }

    @Override
    public void addRecentlyDamagedPlayer(UUID uuid) {
        this.recentlyDamagedPlayers.add(uuid);
    }

    @Override
    public void removeRecentlyDamagedPlayer(UUID uuid) {
        this.recentlyDamagedPlayers.remove(uuid);
    }

    @Override
    public void setHideNametags(GameProfile target, boolean hideNametags) {
        if (hideNametags) {
            if (!this.hiddenNametags.contains(target)) {
                this.hiddenNametags.add(target);
            }
        } else {
            this.hiddenNametags.remove(target);
        }
    }

    @Override
    public boolean isNametagsHidden(GameProfile target) {
        return this.hiddenNametags.contains(target);
    }

    @Override
    public Collection<GameProfile> getHiddenNametags() {
        return Collections.unmodifiableCollection(hiddenNametags);
    }

    @Override
    public void incrementRoleStatistics(RoleStatisticData data) {
        this.incrementDefaultStatistics(data);

        if (this.role != null) {
            data.addRole(new RoleStatisticData.RoleInfo(this.camp.getColor() + this.camp.getName(), this.role.getName()));
        }
    }

    @Override
    public void incrementDefaultStatistics(StatisticData data) {
        if (!this.isAlive()) {
            data.setDeaths(data.getDeaths() + 1);
            data.setKillStreak(0);
        } else {
            data.setWins(data.getWins() + 1);
            data.setKillStreak(data.getKillStreak() + this.getKills());
        }

        if (this.kills > data.getHighestKills()) {
            data.setHighestKills(this.kills);
        }

        long startTime = gameEngine.getGameHandler().getStartTime();
        long timeMatch = this.deathTime == -1L ? System.currentTimeMillis() - startTime : this.deathTime - startTime;
        if (data.getLongestMatch() == -1L || timeMatch > data.getLongestMatch()) {
            data.setLongestMatch(timeMatch);
        }

        // shortest match
        if (data.getFastestMatch() == -1L || timeMatch < data.getFastestMatch()) {
            data.setFastestMatch(timeMatch);
        }

        data.setPlayTime(data.getPlayTime() + timeMatch);
        data.setMatches(data.getMatches() + 1);

        if (this.killer != null) {
            data.addPlayerDeath(this.killer.getName());
        }

        this.killedPlayers.forEach(gameProfile -> data.addPlayerKill(gameProfile.getName()));
    }

    @Override
    public <T> T getData() {
        return (T) data;
    }

    @Override
    public boolean isNPC() {
        return npc;
    }
}
