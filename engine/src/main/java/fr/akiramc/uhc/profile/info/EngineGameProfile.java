package fr.akiramc.uhc.profile.info;

import com.google.common.collect.Sets;
import fr.akiramc.bukkit.scheduler.ActionRunnable;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.API;
import fr.akiramc.shared.match.Match;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchUHC;
import fr.akiramc.shared.match.profile.defaults.MatchRoleProfile;
import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;
import fr.akiramc.shared.mode.impl.uhc.UHCMode;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.statistics.StatisticData;
import fr.akiramc.shared.statistics.defaults.RoleStatisticData;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.*;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.list.ConfigurationInventories;
import fr.akiramc.uhc.game.scenario.list.MysteryTeamsScenario;
import fr.akiramc.uhc.item.Item;
import fr.akiramc.uhc.minigame.DuelRequest;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.alert.EngineProfileAlert;
import fr.akiramc.uhc.profile.info.alert.ProfileAlert;
import fr.akiramc.uhc.profile.info.color.EngineProfileColor;
import fr.akiramc.uhc.profile.info.color.ProfileColor;
import fr.akiramc.uhc.profile.info.death.EngineProfileDeath;
import fr.akiramc.uhc.profile.info.death.ProfileDeath;
import fr.akiramc.uhc.profile.info.fight.EngineProfileFight;
import fr.akiramc.uhc.profile.info.plate.ProfilePlate;
import fr.akiramc.uhc.game.team.Team;
import fr.akiramc.uhc.utils.GlobalUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.*;
import org.bukkit.block.Biome;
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
    private static final Random RANDOM = new Random();

    private final GameEngine gameEngine;

    private final UUID uniqueId;
    private String name;

    private final UUID randomId = UUID.randomUUID();

    private final Map<UUID, Long> recentlyDamagedPlayers = new HashMap<>();
    private final Map<GameProfile, Long> killedPlayers = new HashMap<>();
    private final List<DuelRequest> duelRequests = new ArrayList<>();
    private final Map<EntityDamageEvent.DamageCause, Integer> invulnerability = new HashMap<>();

    private final ProfileColor color;
    private final ProfileAlert alert;
    private final ProfileFight fight;

    private final MatchUHCProfile matchProfile;

    private Role role;
    private Team originalTeam;
    private Team team;

    private int stunTask = -1;
    private Map<GameProfile, Integer> recentlyDamagedTask = new HashMap<>();

    private boolean cantHit = false;
    private boolean powerDisabled = false;
    private boolean hideDeadPlayers = true;
    private boolean showWoolsInColor = false;
    private boolean ignoreResistance = true;

    private int offlineRemainingTime = 20 * 60;
    private long deathTime = -1L;

    private int kills = 0;
    private int assists = 0;
    private int minedDiamonds = 0;
    private int minedGold = 0;
    private int minedIron = 0;
    private int goldenApplesEaten = 0;
    private int arrowsShot = 0;
    private int arrowsHit = 0;
    private double damageTaken = 0;
    private double damageDealt = 0;

    private QuickRoleInfo forcedRole = null;

    private Pair<GameProfile, Long> killerPair = Pair.of(null, -1L);

    private int totalExperience = 0;
    private int level = 0;
    private float experience = 0;
    private ItemStack[] deathInventory = null;
    private ItemStack[] deathArmor = null;
    private Location deathLocation = null;

    private ProfileDeath deathProcess;
    private ProfilePlate plate;

    private Object data;

    private boolean npc = false;

    private final Set<GameProfile> hiddenNametags = Sets.newConcurrentHashSet();

    private boolean obfuscatedDeath = false;

    private int packPanelState = 1;

    public EngineGameProfile(GameEngine gameEngine, Module module, String name, UUID uniqueId) {
        this.gameEngine = gameEngine;
        this.name = name;
        this.uniqueId = uniqueId;

        this.color = new EngineProfileColor(gameEngine, this);
        this.alert = new EngineProfileAlert(gameEngine, this);
        this.fight = new EngineProfileFight(this);

        if (module == null) {
            this.matchProfile = null;
            return;
        }

        MatchData<? extends Match> matchData = module.getMatchData();
        this.matchProfile = matchData.getMatch() instanceof MatchUHC matchUHC ? matchUHC.createProfile(this.uniqueId) : null;
    }

    public EngineGameProfile(GameEngine gameEngine, Module module, Player player) {
        this(gameEngine, module, player.getName(), player.getUniqueId());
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

        if (player == null) {
            return;
        }

        player.teleport(lobby);
    }

    public void clearInventory() {
        Player player = getPlayer();

        if (player == null) {
            return;
        }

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
        if (isAlive()) {
            player.setGameMode(GameMode.SURVIVAL);
        }
    }

    public void refreshHotbar() {
        this.refreshHotbar(false, GameMode.ADVENTURE);
    }

    public void refreshHotbar(boolean staff, GameMode gameMode) {
        Player player = getPlayer();

        if (player == null) {
            return;
        }
        UUID inventoryEditor = gameEngine.getGameHandler().getGameConfiguration().getInventories().getInventoryEditor();
        if (inventoryEditor != null && inventoryEditor.equals(this.uniqueId)) {
            gameEngine.getGameHandler().getGameConfiguration().getInventories().setInventoryEditor(null);
        }

        this.clearInventory();
        if (gameMode != null) {
            player.setGameMode(gameMode);
        }
        for (Item lobbyItem : gameEngine.getItemHandler().getItems()) {
            if (!((lobbyItem.isOnlyHost() && !this.hasHostAccess()) || (lobbyItem.isStaff() && !staff) || lobbyItem.isSpectator())) {
                ItemStack item = lobbyItem.getItemStack(player);
                if (item != null) {
                    player.getInventory().setItem(lobbyItem.getSlot(), item);
                }
            }
        }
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

        SitUtil.sit(player, false);
        gameEngine.getGameHandler().getPlayers().remove(this.uniqueId);
        player.setGameMode(GameMode.SPECTATOR);

        if (staff) {
            for (Player target : Bukkit.getOnlinePlayers()) {
                Profile targetProfile = API.getProfileHandler().getProfile(target.getUniqueId());
                if (!targetProfile.getStaff().isStaff()) {
                    target.hidePlayer(player);
                }
            }
        }

        for (Item item : gameEngine.getItemHandler().getItems()) {
            if (item.isDisabledInStaffMode() && staff) {
                continue;
            }

            if ((item.isStaff() && staff) || item.isSpectator()) {
                ItemStack itemStack = item.getItemStack(player);
                if (itemStack != null) {
                    player.getInventory().setItem(item.getSlot(), itemStack);
                }

            }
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

        if (host != null && host.equals(this.uniqueId)) {
            return true;
        }

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        UHCMode mode = API.getModeHandler().getMode(module.getModeId());
        if (mode.hasPermission(this.uniqueId)) {
            return true;
        }

        Profile profile = API.getProfileHandler().getProfile(this.uniqueId);

        return profile != null && (profile.getStaff().isStaff() || profile.getRanks().hasPermission(RankWeight.ADMIN));
    }

    @Override
    public boolean hasHostAccess() {
        return isMainHost() || gameEngine.getGameHandler().getCoHosts().contains(this.uniqueId);
    }

    @Override
    public void handleRandomTeleport() {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        World gameWorld = gameEngine.getWorldHandler().getGameWorld();
        WorldBorder border = gameWorld.getWorldBorder();

        double x = RANDOM.nextInt((int) (border.getSize() / 2)) * (RANDOM.nextBoolean() ? 1 : -1);
        double z = RANDOM.nextInt((int) (border.getSize() / 2)) * (RANDOM.nextBoolean() ? 1 : -1);
        double y = gameWorld.getHighestBlockYAt((int) x, (int) z);

        Location randomLocation = new Location(gameWorld, x, y, z);
        player.teleport(randomLocation);
    }

    @Override
    public void handleScatter() {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        EngineGameHandler gameHandler = gameEngine.getGameHandler();
        if (isAlive() || !gameHandler.getSpectators().contains(this.uniqueId)) {
            return;
        }

        gameHandler.getSpectators().remove(this.uniqueId);
        gameHandler.getPlayers().add(this.uniqueId);
        gameHandler.getPlayingPlayers().add(this.uniqueId);
        this.handleRandomTeleport();
        player.setGameMode(GameMode.SURVIVAL);

        clearInventory();
        ConfigurationInventories inventories = gameHandler.getGameConfiguration().getInventories();
        player.getInventory().setContents(inventories.getStartInventory());
        player.getInventory().setArmorContents(inventories.getStartArmor());
    }

    @Override
    public void handleDeath(Player killer, boolean disconnect) {
        Module module = gameEngine.getModuleHandler().getCurrentModule();

        Bukkit.getScheduler().cancelTask(this.stunTask);
        this.stunTask = -1;

        gameEngine.getGameHandler().getPlayers().remove(this.uniqueId);

        this.deathTime = System.currentTimeMillis();

        if (module.isAnnounceDeath()) {
            if (gameEngine.getModuleHandler().getCurrentModule().hasRoles()) {
                this.sendDeathMessage(disconnect);
            } else {
                GameProfile killerProfile = killer == null ? null : gameEngine.getProfileHandler().getProfile(killer.getUniqueId());
                Team killerTeam = killer == null ? null : killerProfile.getTeam();

                String prefix = team == null ? "§a" : team.getPrefix();
                String killerPrefix = killerTeam == null ? "§c" : killerTeam.getPrefix();

                MysteryTeamsScenario mysteryTeamsScenario = gameEngine.getGameHandler().getScenarioHandler().getEnabledScenario(MysteryTeamsScenario.class);
                if (mysteryTeamsScenario != null) {
                    prefix = "§a";
                    killerPrefix = "§c";
                }

                if (killer == null || module.isHideKiller()) {
                    Bukkit.broadcastMessage(CC.prefix(prefix + name + " §fest mort.", CC.UHC_PREFIX));
                } else {
                    Bukkit.broadcastMessage(CC.prefix(prefix + name + " §ea été tué(e) par " + killerPrefix + killer.getName(), CC.UHC_PREFIX));
                }

                Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
                    if (mysteryTeamsScenario != null && team != null) {
                        int remainingMembers = Math.toIntExact(team.getMembers().stream()
                                .filter(GameProfile::isAlive)
                                .count());

                        if (remainingMembers == 0) {
                            Bukkit.broadcastMessage(CC.prefix("§fTous les membres de l'équipe §c" + team.getPrefix() + team.getName() + "§f sont morts.", CC.UHC_PREFIX));
                        } else {
                            Bukkit.broadcastMessage(CC.prefix("Il reste un total de §a" + remainingMembers + " joueurs§f dans cette équipe.", CC.UHC_PREFIX));
                        }

                    }
                }, 1);

                deathLocation.getWorld().playSound(deathLocation, Sound.IRONGOLEM_DEATH, 1f, 1f);
                deathLocation.getWorld().spigot().strikeLightningEffect(deathLocation, true);
            }

            if (disconnect) {
                ItemStack[] deathInventory = this.getDeathInventory();
                ItemStack[] deathArmor = this.getDeathArmor();
                Location deathLocation = this.getDeathLocation();

                if (deathInventory != null && deathArmor != null && deathLocation != null) {
                    List<ItemStack> handledInventory;
                    List<ItemStack> handledArmor;

                    if (role != null) {
                        handledInventory = EngineProfileDeath.removePowers(this.role,
                                new ArrayList<>(Arrays.asList(deathInventory)));
                         handledArmor = EngineProfileDeath.removePowers(this.role,
                                new ArrayList<>(Arrays.asList(deathArmor)));
                    } else {
                        handledInventory = new ArrayList<>(Arrays.asList(deathInventory));
                        handledArmor = new ArrayList<>(Arrays.asList(deathArmor));
                    }

                    EngineProfileDeath.dropStuff(gameEngine, handledInventory.toArray(new ItemStack[0]),
                            handledArmor.toArray(new ItemStack[0]), deathLocation);

                    if (killer != null) {
                        killer.setLevel(killer.getLevel() + 8);
                    }
                }
            }
        }

        gameEngine.getGameHandler().getWinHandler().attemptWin();
    }

    @Override
    public void handleDeath(Player killer) {
        this.handleDeath(killer, false);
    }

    @Override
    public Camp getCamp() {
        if (this.team != null) {
            return this.team.getCamp();
        }
        return null;
    }

    @Override
    public Camp getOriginalCamp() {
        if (this.originalTeam != null) {
            return this.originalTeam.getCamp();
        }
        return null;
    }

    @Override
    public void sendDeathMessage(boolean disconnect) {
        String disconnectDeath = disconnect ? " §c§ode déconnexion..." : "";
        List<String> messages = new ArrayList<>();

        Camp originalCamp = this.originalTeam == null ? null : this.originalTeam.getCamp();

        String campDisplay = originalCamp == null ? "§6" : originalCamp.getColor().toString();
        messages.add("§8§m+----------------------------------------+");
        messages.add(" §8» §f§l" + this.name + " §7est mort." + disconnectDeath);
        if (this.role != null) {
            String roleDeathInformation = role.getDeathInformation();
            String additionalDisplay = roleDeathInformation != null ? " §8(§f" + roleDeathInformation + "§8)" : "";
            messages.add(" §8» §7Son rôle était: " + campDisplay + this.role.getName() + "§7." + additionalDisplay);
        }
        messages.add("§8§m+----------------------------------------+");

        if (!obfuscatedDeath) {
            for (String message : messages) {
                Bukkit.broadcastMessage(message);
            }
            Bukkit.getOnlinePlayers().forEach(player -> player.playSound(player.getLocation(), Sound.WITHER_DEATH, 0.5f, 1f));
        }
    }

    @Override
    public boolean isAlive() {
        return npc || gameEngine.getGameHandler().getPlayers().contains(this.uniqueId);
    }

    @Override
    public boolean hasPlayed() {
        return npc || gameEngine.getGameHandler().getPlayingPlayers().contains(this.uniqueId);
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

        GameRemoveMaxHealthPlayerEvent event = new GameRemoveMaxHealthPlayerEvent(player, this, health);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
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

        GameAddMaxHealthPlayerEvent event = new GameAddMaxHealthPlayerEvent(player, this, health);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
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

        if (!overrideWater) {
            Player player = this.getPlayer();
            if (player == null) {
                return;
            }

            player.setFireTicks(ticks);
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
            return distance + " " + arrow;
        }

        return arrow;
    }

    @Override
    public Collection<UUID> getRecentlyDamagedPlayers() {
        recentlyDamagedPlayers.entrySet().removeIf(entry -> System.currentTimeMillis() - entry.getValue() > 30_000);
        return Collections.unmodifiableCollection(recentlyDamagedPlayers.keySet());
    }

    @Override
    public void addRecentlyDamagedPlayer(UUID uuid) {
        this.recentlyDamagedPlayers.put(uuid, System.currentTimeMillis());
    }

    @Override
    public void removeRecentlyDamagedPlayer(UUID uuid) {
        this.recentlyDamagedPlayers.remove(uuid);
    }

    @Override
    public void setHideNametags(GameProfile target, boolean hideNametags) {
        if (hideNametags) {
            this.hiddenNametags.add(target);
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
    public void incrementMatchStatistics() {
        if (this.matchProfile == null) {
            return;
        }

        matchProfile.setMinedDiamonds(minedDiamonds);
        matchProfile.setMinedGold(minedGold);
        matchProfile.setKills(kills);
        matchProfile.setAssists(assists);

        matchProfile.setGoldenAppleEaten(goldenApplesEaten);
        matchProfile.setArrowShot(arrowsShot);
        matchProfile.setArrowHit(arrowsHit);
        matchProfile.setDamageTaken(damageTaken);
        matchProfile.setDamageDealt(damageDealt);

        GameProfile killerProfile = this.killerPair.getLeft();
        long timeAlive = this.killerPair.getRight();

        UUID killerUniqueId = killerProfile == null ? new UUID(0, 0) : killerProfile.getUniqueId();

        matchProfile.setDeathData(killerUniqueId, timeAlive);

        for (Map.Entry<GameProfile, Long> killData : this.killedPlayers.entrySet()) {
            matchProfile.addKillData(killData.getKey().getUniqueId(), killData.getValue());
        }

        if (matchProfile instanceof MatchRoleProfile roleProfile) {

            if (role != null) {
                roleProfile.setRoleName(role.getCamp().getColor() + role.getName());
            }

            if (team != null) {
                matchProfile.setTeamName(team.getPrefix() + team.getName());
            }
        }
    }

    @Override
    public void incrementRoleStatistics(RoleStatisticData data) {
        this.incrementDefaultStatistics(data);

        if (this.role != null) {
            data.addRole(new RoleStatisticData.RoleInfo(this.role.getCamp().getColor() + this.role.getCamp().getName(), this.role.getName()));
        }
    }

    @Override
    public void incrementDefaultStatistics(StatisticData data) {
        if (!this.isAlive()) {
            data.setDeaths(data.getDeaths() + 1);
        } else {
            data.setWins(data.getWins() + 1);
        }

        if (this.kills > data.getHighestKills()) {
            data.setHighestKills(this.kills);
        }

        data.setDamageDealt(data.getDamageDealt() + this.damageDealt);
        data.setDamageTaken(data.getDamageTaken() + this.damageTaken);

        long startTime = gameEngine.getGameHandler().getStartTime();
        long timeMatch = this.deathTime == -1L ? System.currentTimeMillis() - startTime : this.deathTime - startTime;
        if (data.getLongestMatch() == -1L || timeMatch > data.getLongestMatch()) {
            data.setLongestMatch(timeMatch);
        }

        if (data.getFastestMatch() == -1L || timeMatch < data.getFastestMatch()) {
            data.setFastestMatch(timeMatch);
        }

        data.setPlayTime(data.getPlayTime() + timeMatch);
        data.setMatches(data.getMatches() + 1);

        GameProfile killerProfile = killerPair.getLeft();

        if (killerProfile != null) {
            data.addPlayerDeath(killerProfile.getUniqueId());
        }

        this.killedPlayers.keySet().forEach(profile -> data.addPlayerKill(profile.getUniqueId()));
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
