package fr.akiramc.uhc.game.listener;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.player.menu.staff.ViewInventoryMenu;
import fr.akiramc.bukkit.util.EffectUtils;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.actionbar.ActionBarValue;
import fr.akiramc.uhc.events.game.list.player.list.*;
import fr.akiramc.uhc.events.other.PlayerDamageByPlayerEvent;
import fr.akiramc.uhc.events.other.PlayerShootEvent;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.configuration.list.*;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.BlockPlacePower;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.npc.EngineNPC;
import fr.akiramc.uhc.ore.OreHiderHandler;
import fr.akiramc.uhc.ore.OreHiderPlayer;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.ProfileAlert;
import fr.akiramc.uhc.profile.info.alert.impl.*;
import fr.akiramc.uhc.profile.info.death.EngineProfileDeath;
import fr.akiramc.uhc.game.team.Team;
import fr.akiramc.uhc.utils.Random;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BrewingStand;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.world.PortalCreateEvent;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.github.paperspigot.PaperSpigotConfig;

@RequiredArgsConstructor
public class GameListener implements Listener {
    public static final String LAST_NPC_DAMAGE = "last_npc_damage";

    private final GameEngine gameEngine;
    private final EngineGameHandler gameHandler;

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPowerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        Role role = profile.getRole();

        if (role == null) {
            return;
        }

        ItemStack item = event.getItem();
        for (Power power : role.getPowers()) {
            if (power instanceof ItemPower itemPower && !(power instanceof BlockPlacePower)) {
                if (itemPower.isSimilar(item) && itemPower.isCancelInteraction(player)) {
                    event.setCancelled(true);

                    Bukkit.getScheduler().runTaskLater(gameEngine, player::updateInventory, 1);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPowerInteract(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        Role role = profile.getRole();

        if (role == null) {
            return;
        }

        ItemStack item = player.getItemInHand();
        for (Power power : role.getPowers()) {
            if (power instanceof ItemPower itemPower && !(power instanceof BlockPlacePower)) {
                if (itemPower.isSimilar(item) && itemPower.isCancelInteraction(player)) {
                    event.setCancelled(true);

                    Bukkit.getScheduler().runTaskLater(gameEngine, player::updateInventory, 1);
                }
            }
        }
    }

    @EventHandler
    public void onNPC(EntityDamageEvent event) {
        Entity entity = event.getEntity();

        if (!entity.hasMetadata(LAST_NPC_DAMAGE) || !entity.hasMetadata(EngineNPC.NPC_METADATA)) {
            return;
        }

        long lastDamage = entity.getMetadata(LAST_NPC_DAMAGE).get(0).asLong();
        if (System.currentTimeMillis() - lastDamage < 500) {
            event.setCancelled(true);
        } else {
            entity.setMetadata(LAST_NPC_DAMAGE, new FixedMetadataValue(gameEngine, System.currentTimeMillis()));
        }
    }

    @EventHandler
    public void onPowerPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        Role role = profile.getRole();

        if (event.getBlock().getType() == Material.BEDROCK) {
            event.setCancelled(true);
            return;
        }

        if (role == null) {
            return;
        }

        for (Power power : role.getPowers()) {
            if (power instanceof BlockPlacePower blockPlacePower) {
                if (blockPlacePower.isSimilar(player.getItemInHand()) && blockPlacePower.isCancelInteraction(player)) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;

        if (Timers.INVINCIBILITY.isLoading())
            event.setCancelled(true);
        if (gameEngine.getProfileHandler().getProfile((Player) event.getEntity()).getDeathProcess() != null)
            event.setCancelled(true);
    }

    @EventHandler
    public void onDeath(GameDeathPlayerEvent event) {
        EngineGameProfile profile = (EngineGameProfile) event.getProfile();
        Player killer = event.getKiller();

        for (GameProfile targetProfile : gameEngine.getProfileHandler().getProfiles()) {
            if (killer != null && killer.getUniqueId().equals(targetProfile.getUniqueId())) {
                continue;
            }

            if (targetProfile.getRecentlyDamagedPlayers().contains(profile.getUniqueId())) {
                targetProfile.setAssists(targetProfile.getAssists() + 1);
            }
        }

        if (killer == null) {
            profile.getAlert().handleAlert(PlayerPVEAlert.class, false);
            return;
        }

        EngineGameProfile killerProfile = gameEngine.getProfileHandler().getProfile(killer);
        killerProfile.setKills(killerProfile.getKills() + 1);
        long timeAlive = System.currentTimeMillis() - gameHandler.getStartTime();

        killerProfile.getKilledPlayers().put(profile, timeAlive);

        Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
            long duration = gameEngine.getGameHandler().getDuration();
            if (duration <= 50 * 60) {
                killerProfile.getAlert().handleAlert(WildboarAlert.class, false, profile);
            }

            if (profile.getCamp() != null && killerProfile.getCamp() != null && profile.getCamp().equals(killerProfile.getCamp())) {
                killerProfile.getAlert().handleAlert(FreeKillAlert.class, false, profile);
            }

            profile.getAlert().handleAlert(PlayerDeathAlert.class, false, killerProfile);
        }, 1);

        profile.setKillerPair(Pair.of(killerProfile, timeAlive));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSuffocationDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player && event.getCause() == EntityDamageEvent.DamageCause.SUFFOCATION) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        EngineGameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        Module module = gameEngine.getModuleHandler().getCurrentModule();

        event.setDeathMessage(null);
        event.setKeepInventory(true);

        if (profile.isNPC()) {
            return;
        }

        if (!gameHandler.getPlayers().contains(player.getUniqueId()) || profile.getDeathProcess() != null) {
            return;
        }

        profile.setLevel(player.getLevel());
        profile.setExperience(player.getExp());
        profile.setTotalExperience(player.getTotalExperience());

        profile.setDeathLocation(player.getLocation());
        profile.setDeathArmor(player.getInventory().getArmorContents());
        profile.setDeathInventory(player.getInventory().getContents());

        if (module.isWaitBeforeDeath()) {
            EngineProfileDeath deathProcess = new EngineProfileDeath(gameEngine, profile, player.getKiller(), player.getLocation(),
                    player.getInventory().getContents(), player.getInventory().getArmorContents());
            profile.setDeathProcess(deathProcess);

            Bukkit.getScheduler().runTaskLater(gameEngine, () -> deathProcess.setDeathLocation(player.getLocation()), 10);

            Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
                deathProcess.setDeathLocation(player.getLocation());
                player.spigot().respawn();
                deathProcess.start();
                Bukkit.getPluginManager().callEvent(new GamePreDeathPlayerEvent(deathProcess, player, profile));
            }, 15);
        } else {
            new EngineProfileDeath(gameEngine, profile, player.getKiller(), player.getLocation(), player.getInventory().getContents(),
                    player.getInventory().getArmorContents()).end();
        }
    }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (gameHandler.getStartHandler().isStarting()) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, "Le jeu est en train de démarrer.");
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();
        if (!(event.getRightClicked() instanceof Player target)) {
            return;
        }

        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
        if (!profile.isAlive() && targetProfile.isAlive()) {
            BukkitAPI.getMenuHandler().openMenu(player, new ViewInventoryMenu(target, null) {
                @Override
                protected boolean isValid(ItemStack itemStack) {
                    if (gameEngine.getGameHandler().isPrivateServer() || profile.hasHostAccess()) {
                        return true;
                    }

                    if (!itemStack.hasItemMeta() || !itemStack.getItemMeta().hasDisplayName()) {
                        return true;
                    }
                    return !ItemPower.isPowerName(itemStack.getItemMeta().getDisplayName());
                }

                @Override
                protected ItemStack getOptionalItemStack() {
                    if (!gameEngine.getGameHandler().isPrivateServer() && !profile.hasHostAccess()) {
                        return null;
                    }

                    Role role = targetProfile.getRole();
                    Camp camp = targetProfile.getCamp();
                    return new ItemBuilder(Material.NETHER_STAR).setName("§6§lInformations").setLore(
                            " ",
                            "§8┃ Informations:",
                            " §8» §7Joueur: §c" + target.getName(),
                            " §8» §7Rôle: " + (role == null ? "§cAucun" : role.getCamp().getColor() + role.getName()),
                            " §8» §7Camp: " + (role == null ? "§cAucun" : camp.getColor() + camp.getName()),
                            " ",
                            "§8┃ Statistiques:",
                            " §8» §7Kills: §c" + targetProfile.getKills(),
                            " §8» §7Assists: §c" + targetProfile.getAssists(),
                            " §8» §7Diamants minés: §c" + targetProfile.getMinedDiamonds(),
                            " §8» §7Or miné: §c" + targetProfile.getMinedGold(),
                            " "
                    ).toItemStack();
                }
            });
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        EngineGameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
        Profile profile = API.getProfileHandler().getProfile(event.getPlayer().getUniqueId());

        String name = profile.getDisplayName();
        gameProfile.setName(name);

        if (gameHandler.getGameState() == GameState.WAITING) {
            return;
        }

        boolean alive = gameHandler.getPlayers().contains(player.getUniqueId());
        ProfileStaff staff = profile.getStaff();
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Profile onlineProfile = API.getProfileHandler().getProfile(onlinePlayer.getUniqueId());
            if (onlineProfile.getStaff().isStaff() && !staff.isStaff()) {
                player.hidePlayer(onlinePlayer);
            }
        }

        if (!alive) {
            gameProfile.setSpectator(staff.isStaff());

            if (!gameHandler.getPlayingPlayers().contains(player.getUniqueId())) {
                if (!staff.isStaff()) {
                    gameHandler.getSpectators().add(player.getUniqueId());
                }
            }

            GameSpectatorJoinPlayerEvent gameSpectatorJoinEvent = new GameSpectatorJoinPlayerEvent(player, gameProfile);
            Bukkit.getPluginManager().callEvent(gameSpectatorJoinEvent);

            if (gameSpectatorJoinEvent.getResult() != GameSpectatorJoinPlayerEvent.Result.ALLOW) {
                player.kickPlayer(gameSpectatorJoinEvent.getResultMessage());
            }
            return;
        }

        Bukkit.broadcastMessage("§7▎ §7[§a+§7] §a" + player.getName() + " §fs'est reconnecté.");
        player.sendMessage("§4⚠ §8» §fIl te reste un total de §4" + TimeUtil.niceTimeOM(gameProfile.getOfflineRemainingTime()) +
                " §fminutes de déconnexion.");
        gameProfile.setDeathLocation(null);
        gameProfile.setDeathArmor(null);
        gameProfile.setDeathInventory(null);

        GameJoinPlayerEvent gameJoinPlayerEvent = new GameJoinPlayerEvent(player, gameProfile);
        Bukkit.getPluginManager().callEvent(gameJoinPlayerEvent);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (gameEngine.getProfileHandler().getProfile(event.getPlayer()).getDeathProcess() != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);

        if (gameHandler.getGameState() != GameState.PLAYING) {
            return;
        }

        if (profile.isAlive()) {
            Bukkit.broadcastMessage("§7▎ §7[§c-§7] §c" + player.getName() + " §fs'est déconnecté. Il a §6" +
                    TimeUtil.niceTimeOM(profile.getOfflineRemainingTime()) + " minutes §fpour se reconnecter.");

            profile.setDeathArmor(player.getInventory().getArmorContents());
            profile.setDeathInventory(player.getInventory().getContents());
            profile.setDeathLocation(player.getLocation());

            GameLeavePlayerEvent gameLeavePlayerEvent = new GameLeavePlayerEvent(player, profile, profile.getOfflineRemainingTime());
            Bukkit.getPluginManager().callEvent(gameLeavePlayerEvent);
        }

        if (!gameHandler.getPlayingPlayers().contains(player.getUniqueId())) {
            gameHandler.getSpectators().remove(player.getUniqueId());
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        Material material = block.getType();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        ProfileAlert alert = profile.getAlert();
        ConfigurationLimits limits = gameHandler.getGameConfiguration().getLimits();

        if (gameEngine.getProfileHandler().getProfile(event.getPlayer()).getDeathProcess() != null) {
            event.setCancelled(true);
            return;
        }

        if (!profile.isAlive()) {
            return;
        }

        if (!block.getWorld().equals(gameEngine.getWorldHandler().getGameWorld())) {
            return;
        }

        OreHiderHandler oreHiderHandler = gameEngine.getOreHiderHandler();

        switch (material) {
            case STONE -> {
                byte data = block.getData();
                if (data == 1 || data == 3 || data == 5) {
                    event.setCancelled(true);
                    event.getBlock().setType(Material.AIR);
                    final int x = (int) block.getLocation().getX();
                    final int y = (int) block.getLocation().getY();
                    final int z = (int) block.getLocation().getZ();
                    block.getWorld().dropItemNaturally(new Location(block.getWorld(), x, y, z).add(0.5, 0.0, 0.5),
                            new ItemStack(Material.COBBLESTONE));
                }
            }
            case DIAMOND_ORE -> {
                OreHiderPlayer oreHiderPlayer = oreHiderHandler.getPlayer(player.getUniqueId());
                if (oreHiderPlayer != null && oreHiderHandler.isEnabled()) {
                    block.setType(Material.STONE);
                    return;
                }

                if (block.hasMetadata("fake_ore")) {
                    block.setType(Material.AIR);
                    alert.handleAlert(FakeDiamondOreAlert.class, false);
                    return;
                }

                alert.handleAlert(DiamondOreAlert.class, false);

                profile.setMinedDiamonds(profile.getMinedDiamonds() + 1);
                if (limits.getDiamondLimit() > 0) {
                    if (profile.getMinedDiamonds() > limits.getDiamondLimit()) {
                        block.setType(Material.GOLD_ORE);
                    } else {
                        GameAPI.getActionBarHandler().addActionBarValue(player, new ActionBarValue("DIAMOND_LIMIT", "Vous venez de miner un §bdiamant " +
                                "§7(§a§l" + profile.getMinedDiamonds() + "§a/" + limits.getDiamondLimit() + "§7)"));
                    }
                }
            }
            case GOLD_ORE -> {
                OreHiderPlayer oreHiderPlayer = oreHiderHandler.getPlayer(player.getUniqueId());
                if (oreHiderPlayer != null && oreHiderHandler.isEnabled()) {
                    block.setType(Material.STONE);
                    return;
                }

                alert.handleAlert(GoldOreAlert.class, false);

                profile.setMinedGold(profile.getMinedGold() + 1);
                if (limits.getGoldLimit() > 0) {
                    if (profile.getMinedGold() > limits.getGoldLimit()) {
                        event.setCancelled(true);
                        block.setType(Material.AIR);
                        player.giveExp(2 * 4);
                    }
                }
            }
            case IRON_ORE -> {
                profile.setMinedIron(profile.getMinedIron() + 1);
                if (limits.getIronLimit() > 0) {
                    if (profile.getMinedIron() > limits.getIronLimit()) {
                        event.setCancelled(true);
                        block.setType(Material.AIR);
                        player.giveExp(2 * 4);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onClick(EnchantItemEvent event) {
        Player player = event.getEnchanter();
        ConfigurationEnchantments enchantments = gameHandler.getGameConfiguration().getEnchantments();
        ItemStack item = event.getItem();

        if (event.getEnchantsToAdd().containsKey(Enchantment.KNOCKBACK) && !gameHandler.getGameConfiguration().getRules().isKnockback()) {
            event.getEnchantsToAdd().remove(Enchantment.KNOCKBACK);
        }

        switch (item.getType()) {
            case BOW -> {
                if (!event.getEnchantsToAdd().containsKey(Enchantment.ARROW_DAMAGE)) {
                    return;
                }
                if (event.getEnchantsToAdd().get(Enchantment.ARROW_DAMAGE) > enchantments.getPowerLimit()) {
                    event.setCancelled(true);
                    player.sendMessage(CC.prefix("§cTu as atteint la limite d'enchantement pour cet item.", CC.UHC_PREFIX));
                }
            }
            case IRON_HELMET, IRON_CHESTPLATE, IRON_LEGGINGS, IRON_BOOTS -> {
                if (!event.getEnchantsToAdd().containsKey(Enchantment.PROTECTION_ENVIRONMENTAL)) {
                    return;
                }
                if (event.getEnchantsToAdd().get(Enchantment.PROTECTION_ENVIRONMENTAL) > enchantments.getIronProtectionLimit()) {
                    event.setCancelled(true);
                    player.sendMessage(CC.prefix("§cTu as atteint la limite d'enchantement pour cet item.", CC.UHC_PREFIX));
                }
            }
            case DIAMOND_HELMET, DIAMOND_CHESTPLATE, DIAMOND_LEGGINGS, DIAMOND_BOOTS -> {
                if (!event.getEnchantsToAdd().containsKey(Enchantment.PROTECTION_ENVIRONMENTAL)) {
                    return;
                }
                if (event.getEnchantsToAdd().get(Enchantment.PROTECTION_ENVIRONMENTAL) > enchantments.getDiamondProtectionLimit()) {
                    event.setCancelled(true);
                    player.sendMessage(CC.prefix("§cTu as atteint la limite d'enchantement pour cet item.", CC.UHC_PREFIX));
                }
            }
            case IRON_SWORD -> {
                if (!event.getEnchantsToAdd().containsKey(Enchantment.DAMAGE_ALL)) {
                    return;
                }
                if (event.getEnchantsToAdd().get(Enchantment.DAMAGE_ALL) > enchantments.getIronSharpnessLimit()) {
                    event.setCancelled(true);
                    player.sendMessage(CC.prefix("§cTu as atteint la limite d'enchantement pour cet item.", CC.UHC_PREFIX));
                }
            }
            case DIAMOND_SWORD -> {
                if (!event.getEnchantsToAdd().containsKey(Enchantment.DAMAGE_ALL)) {
                    return;
                }
                if (event.getEnchantsToAdd().get(Enchantment.DAMAGE_ALL) > enchantments.getDiamondSharpnessLimit()) {
                    event.setCancelled(true);
                    player.sendMessage(CC.prefix("§cTu as atteint la limite d'enchantement pour cet item.", CC.UHC_PREFIX));
                }
            }
        }

        ConfigurationRules rules = gameHandler.getGameConfiguration().getRules();
        if (item.getEnchantments().containsKey(Enchantment.KNOCKBACK) && !rules.isKnockback()) {
            event.setCancelled(true);
            player.sendMessage(CC.prefix("§cTu ne peux pas utiliser cet enchantement.", CC.UHC_PREFIX));
        }

        if (item.getEnchantments().containsKey(Enchantment.ARROW_KNOCKBACK) && !rules.isPunch()) {
            event.setCancelled(true);
            player.sendMessage(CC.prefix("§cTu ne peux pas utiliser cet enchantement.", CC.UHC_PREFIX));
        }

    }

    @EventHandler
    public void onAnvil(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        ConfigurationEnchantments enchantments = gameHandler.getGameConfiguration().getEnchantments();
        ItemStack item = event.getCurrentItem();

        if (item == null || item.getType() == Material.AIR || event.getInventory().getType() != InventoryType.ANVIL || event.getSlot() != 2) {
            return;
        }

        switch (item.getType()) {
            case BOW -> {
                if (item.containsEnchantment(Enchantment.ARROW_DAMAGE)) {
                    if (item.getEnchantmentLevel(Enchantment.ARROW_DAMAGE) > enchantments.getPowerLimit()) {
                        event.setCancelled(true);
                        player.sendMessage(CC.prefix("§cTu as atteint la limite d'enchantement pour cet item.", CC.UHC_PREFIX));
                    }
                }
            }
            case IRON_HELMET, IRON_CHESTPLATE, IRON_LEGGINGS, IRON_BOOTS -> {
                if (item.getEnchantments().containsKey(Enchantment.PROTECTION_ENVIRONMENTAL)) {
                    if (item.getEnchantmentLevel(Enchantment.PROTECTION_ENVIRONMENTAL) > enchantments.getIronProtectionLimit()) {
                        event.setCancelled(true);
                        player.sendMessage(CC.prefix("§cTu as atteint la limite d'enchantement pour cet item.", CC.UHC_PREFIX));
                    }
                }
            }
            case DIAMOND_HELMET, DIAMOND_CHESTPLATE, DIAMOND_LEGGINGS, DIAMOND_BOOTS -> {
                if (item.getEnchantments().containsKey(Enchantment.PROTECTION_ENVIRONMENTAL)) {
                    if (item.getEnchantmentLevel(Enchantment.PROTECTION_ENVIRONMENTAL) > enchantments.getDiamondProtectionLimit()) {
                        event.setCancelled(true);
                        player.sendMessage(CC.prefix("§cTu as atteint la limite d'enchantement pour cet item.", CC.UHC_PREFIX));
                    }
                }
            }
            case IRON_SWORD -> {
                if (item.getEnchantments().containsKey(Enchantment.DAMAGE_ALL)) {
                    if (item.getEnchantmentLevel(Enchantment.DAMAGE_ALL) > enchantments.getIronSharpnessLimit()) {
                        event.setCancelled(true);
                        player.sendMessage(CC.prefix("§cTu as atteint la limite d'enchantement pour cet item.", CC.UHC_PREFIX));
                    }
                }
            }
            case DIAMOND_SWORD -> {
                if (item.getEnchantments().containsKey(Enchantment.DAMAGE_ALL)) {
                    if (item.getEnchantmentLevel(Enchantment.DAMAGE_ALL) > enchantments.getDiamondSharpnessLimit()) {
                        event.setCancelled(true);
                        player.sendMessage(CC.prefix("§cTu as atteint la limite d'enchantement pour cet item.", CC.UHC_PREFIX));
                    }
                }
            }
        }

        ConfigurationRules rules = gameHandler.getGameConfiguration().getRules();
        if (item.getEnchantments().containsKey(Enchantment.KNOCKBACK) && !rules.isKnockback()) {
            event.setCancelled(true);
            player.sendMessage(CC.prefix("§cTu ne peux pas utiliser cet enchantement.", CC.UHC_PREFIX));
        }

        if (item.getEnchantments().containsKey(Enchantment.ARROW_KNOCKBACK) && !rules.isPunch()) {
            event.setCancelled(true);
            player.sendMessage(CC.prefix("§cTu ne peux pas utiliser cet enchantement.", CC.UHC_PREFIX));
        }

    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        Player player = (Player) event.getWhoClicked();
        ConfigurationRules rules = gameHandler.getGameConfiguration().getRules();
        Material material = event.getCurrentItem().getType();

        switch (material) {
            case GOLDEN_APPLE:
                if (event.getCurrentItem().getDurability() > 0) {
                    event.setCancelled(true);
                    player.sendMessage(CC.prefix("§cTu ne peux pas craft cet item.", CC.UHC_PREFIX));
                }
                break;
            case DIAMOND_HELMET:
                if (rules.isDiamondHelmet()) {
                    return;
                }

                event.setCancelled(true);
                player.sendMessage(CC.prefix("§cTu ne peux pas craft cet item.", CC.UHC_PREFIX));
            case DIAMOND_CHESTPLATE:
                if (rules.isDiamondChestplate()) {
                    return;
                }

                event.setCancelled(true);
                player.sendMessage(CC.prefix("§cTu ne peux pas craft cet item.", CC.UHC_PREFIX));
                break;
            case DIAMOND_LEGGINGS:
                if (rules.isDiamondLeggings()) {
                    return;
                }

                event.setCancelled(true);
                player.sendMessage(CC.prefix("§cTu ne peux pas craft cet item.", CC.UHC_PREFIX));
                break;
            case DIAMOND_BOOTS:
                if (rules.isDiamondBoots()) {
                    return;
                }

                event.setCancelled(true);
                player.sendMessage(CC.prefix("§cTu ne peux pas craft cet item.", CC.UHC_PREFIX));
                break;
            case FISHING_ROD:
                if (rules.isFishingRod()) {
                    return;
                }

                event.setCancelled(true);
                player.sendMessage(CC.prefix("§cTu ne peux pas craft cet item.", CC.UHC_PREFIX));
                break;
            case LAVA_BUCKET:
                if (rules.isLavaBucket()) {
                    return;
                }

                event.setCancelled(true);
                player.sendMessage(CC.prefix("§cTu ne peux pas craft cet item.", CC.UHC_PREFIX));
                break;
            case FLINT_AND_STEEL:
                if (rules.isFlintAndSteel()) {
                    return;
                }

                event.setCancelled(true);
                player.sendMessage(CC.prefix("§cTu ne peux pas craft cet item.", CC.UHC_PREFIX));
                break;
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        ItemStack itemStack = event.getItem();
        Player player = event.getPlayer();
        ConfigurationRules rules = gameHandler.getGameConfiguration().getRules();

        if (gameEngine.getProfileHandler().getProfile(event.getPlayer()).getDeathProcess() != null) {
            event.setCancelled(true);
            return;
        }

        if (itemStack != null && itemStack.getType() == Material.ENDER_PEARL && !rules.isEnderPearl()) {
            if (itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName()) {
                return;
            }

            event.setCancelled(true);
            player.sendMessage(CC.prefix("§cTu ne peux pas utiliser cet item.", CC.UHC_PREFIX));
        }
    }

    @EventHandler
    public void onHorseMount(VehicleEnterEvent event) {
        if (!(event.getEntered() instanceof Player player)) {
            return;
        }

        ConfigurationRules rules = gameHandler.getGameConfiguration().getRules();
        if (event.getVehicle() instanceof Horse horse && !horse.hasMetadata("BYPASS") && !rules.isHorses()) {
            event.setCancelled(true);
            player.sendMessage(CC.prefix("§cTu ne peux pas monter sur un cheval.", CC.UHC_PREFIX));
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (gameEngine.getProfileHandler().getProfile((Player) event.getWhoClicked()).getDeathProcess() != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void appleRate(LeavesDecayEvent event) {
        handleAppleRate(event.getBlock());
    }

    @EventHandler
    public void onBlockBreakEvent(BlockBreakEvent event) {
        handleAppleRate(event.getBlock());
    }

    private void handleAppleRate(Block block) {
        if (!block.getWorld().equals(gameEngine.getWorldHandler().getGameWorld())) {
            return;
        }

        Location loc = new Location(block.getWorld(), (block.getLocation().getBlockX() + 0.0f), (block.getLocation().getBlockY() + 0.0f),
                (block.getLocation().getBlockZ() + 0.0f));
        double r = Random.RANDOM.nextDouble();

        if (r <= gameHandler.getGameConfiguration().getRates().getAppleRate() * 0.01 && block.getType() == Material.LEAVES) {
            block.setType(Material.AIR);
            block.getWorld().dropItemNaturally(loc, new ItemStack(Material.APPLE));
        }
        if (r <= gameHandler.getGameConfiguration().getRates().getFlintRate() * 0.01 && block.getType() == Material.GRAVEL) {
            block.setType(Material.AIR);
            block.getWorld().dropItemNaturally(loc, new ItemStack(Material.FLINT));
        }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Enderman)) {
            return;
        }

        event.getDrops().clear();

        Block b = event.getEntity().getLocation().getBlock();
        Location loc = new Location(b.getWorld(), b.getLocation().getBlockX() + 0.0,
                b.getLocation().getBlockY() + 0.0, b.getLocation().getBlockZ() + 0.0);
        double r = Random.RANDOM.nextDouble();
        if (r <= gameHandler.getGameConfiguration().getRates().getEnderPearlRate() * 0.01) {
            b.getWorld().dropItemNaturally(loc, new ItemStack(Material.ENDER_PEARL, 1));
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
        if (event.isCancelled()) {
            return;
        }

        if (event.getDamager().hasMetadata(EngineNPC.NPC_METADATA) || event.getEntity().hasMetadata(EngineNPC.NPC_METADATA)) {
            return;
        }

        if (event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
            Bukkit.getPluginManager().callEvent(new PlayerDamageByPlayerEvent(event, (Player) event.getEntity(), (Player) event.getDamager()));
        }

        if (event.getEntity() instanceof Player player && event.getDamager() instanceof Arrow arrow) {
            if (arrow.getShooter() instanceof Player shooter) {
                Bukkit.getPluginManager().callEvent(new PlayerShootEvent(event, player, shooter, arrow));

                Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
                    GameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
                    Team team = playerProfile.getTeam();

                    double health = player.getHealth();
                    String format = String.format("%.1f", health);
                    //shooter.sendMessage(CC.prefix((team == null ? "§c" : team.getPrefix()) + player.getName() + " §fest maintenant à §c" + format, CC.UHC_PREFIX));
                }, 1);
            }
        }
    }

    @EventHandler
    public void onDamage(PlayerShootEvent event) {
        Player player = event.getPlayer();
        Player shooter = event.getShooter();

        GameProfile shooterInfo = gameEngine.getProfileHandler().getProfile(shooter);

        shooterInfo.getFight().handleFight(gameEngine.getProfileHandler().getProfile(player));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDamage(PlayerDamageByPlayerEvent event) {
        Player player = event.getPlayer();
        Player damager = event.getDamager();

        EngineGameProfile damagerInfo = gameEngine.getProfileHandler().getProfile(damager);

        EntityDamageByEntityEvent byEntityEvent = event.getEntityEvent();
        if (byEntityEvent.getDamage() > 0) {
            PotionEffect strengthEffect = damager.getActivePotionEffects().stream().filter(potionEffect -> potionEffect.getType() == PotionEffectType.INCREASE_DAMAGE)
                    .findFirst().orElse(null);
            double strengthEffectAmplifier = strengthEffect == null ? 1 : ((strengthEffect.getAmplifier() + 1) * PaperSpigotConfig.strengthEffectModifier);
            if (strengthEffectAmplifier != 1D) {
                byEntityEvent.setDamage(byEntityEvent.getDamage() * strengthEffectAmplifier);
            }

            PotionEffect weaknessEffect = damager.getActivePotionEffects().stream().filter(potionEffect -> potionEffect.getType() == PotionEffectType.WEAKNESS)
                    .findFirst().orElse(null);
            double weaknessEffectAmplifier = weaknessEffect == null ? 1 : ((weaknessEffect.getAmplifier() + 1) * PaperSpigotConfig.weaknessEffectModifier);
            if (weaknessEffectAmplifier != 1D) {
                byEntityEvent.setDamage(byEntityEvent.getDamage() * weaknessEffectAmplifier);
            }

            if (damagerInfo.getRole() != null && !damagerInfo.getRole().isPassivesDisabled() && damagerInfo.getRole().getStrengthAmplifier() != 1D) {
                byEntityEvent.setDamage(byEntityEvent.getDamage() * (damagerInfo.getRole().getStrengthAmplifier()));
            }
        }

        ItemStack itemInHand = damager.getItemInHand();
        if (damager.getItemInHand() == null || !itemInHand.getType().name().contains("SWORD")) {
            damagerInfo.getAlert().handleAlert(FreePunchAlert.class, false);
        } else if (itemInHand.getType().name().contains("SWORD")) {
            damagerInfo.getFight().handleFight(GameAPI.getProfileHandler().getProfile(player));
        }

        damagerInfo.addRecentlyDamagedPlayer(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onResistanceDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        Role role = profile.getRole();

        if (role == null || profile.isIgnoreResistance()) {
            profile.setIgnoreResistance(false);
            return;
        }

        if (!role.isPassivesDisabled() && role.getResistanceAmplifier() != 1D && event.getDamage() > 0) {
            event.setDamage(event.getDamage() * (role.getResistanceAmplifier()));
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        ItemStack hand = event.getItemDrop().getItemStack();

        if (profile.getRole() == null) {
            return;
        }

        if (gameEngine.getProfileHandler().getProfile(event.getPlayer()).getDeathProcess() != null) {
            event.setCancelled(true);
        }

        for (Power power : profile.getRole().getPowers()) {
            if (!(power instanceof ItemPower itemPower)) {
                continue;
            }

            if (itemPower.isSimilar(hand)) {
                event.setCancelled(true);
                break;
            }
        }
    }

    @EventHandler
    public void onPlayerDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        Player damager = event.getDamager() instanceof Player tmp ? tmp : event.getDamager() instanceof Projectile projectile &&
                projectile.getShooter() instanceof Player tmp2 ? tmp2 : null;
        if (damager == null) {
            return;
        }

        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        GameProfile damagerProfile = gameEngine.getProfileHandler().getProfile(damager);
        if (profile.getTeam() == null || damagerProfile.getTeam() == null) {
            return;
        }

        if (!gameEngine.getGameHandler().getGameConfiguration().getTeams().isFriendlyFire()) {
            if (profile.getTeam().equals(damagerProfile.getTeam())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBlockDispense(BlockDispenseEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onBlockPistonRetract(BlockPistonRetractEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onBlockPistonExtend(BlockPistonExtendEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onProfileDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        EngineGameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        EntityDamageEvent.DamageCause damageCause = event.getCause();

        if (profile.getInvulnerability().containsKey(damageCause)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void cancelHitDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player damager)) {
            return;
        }

        EngineGameProfile damagerInfo = gameEngine.getProfileHandler().getProfile(damager);
        if (damagerInfo.isCantHit()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPortal(PortalCreateEvent event) {
        GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();

        if (gameConfiguration.getNether().hasNether()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPortal(PlayerPortalEvent event) {
        Player player = event.getPlayer();
        GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();
        ConfigurationNether nether = gameConfiguration.getNether();

        if (nether.hasNether() && event.getCause() == PlayerTeleportEvent.TeleportCause.NETHER_PORTAL) {
            event.setCancelled(true);
            player.sendMessage(CC.prefix("§cLe Nether est désactivé.", CC.UHC_PREFIX));
            return;
        }

        if (event.getCause() == PlayerTeleportEvent.TeleportCause.END_PORTAL) {
            event.setCancelled(true);
            player.sendMessage(CC.prefix("§cL'End est désactivé.", CC.UHC_PREFIX));
        }
    }

    @EventHandler
    public void onBrewClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();

        if (event.getInventory().getType() != InventoryType.BREWING) {
            return;
        }

        ItemStack newItem = null;

        ItemStack currentItem = event.getCurrentItem();
        ItemStack targetItemStack = event.getInventory().getItem(3);

        if ((targetItemStack == null || targetItemStack.getType() == Material.AIR) && currentItem != null && event.getClick().name().contains("SHIFT")) {
            newItem = currentItem;
        } else if (event.getSlot() == 3 && event.getHotbarButton() != -1 && event.getClickedInventory().getType() == InventoryType.BREWING) {
            newItem = player.getInventory().getItem(event.getHotbarButton());
        } else if (event.getHotbarButton() == -1 && event.getSlot() == 3) {
            newItem = player.getItemOnCursor();
        }

        if (newItem != null && newItem.getType() != Material.AIR) {
            GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();
            ConfigurationNether nether = gameConfiguration.getNether();

            Material newItemType = newItem.getType();
            if (newItemType == Material.NETHER_STALK) {
                return;
            }

            boolean levelTwo = newItemType == Material.GLOWSTONE_DUST;
            boolean splash = newItemType == Material.SULPHUR;

            if (levelTwo) {
                ItemStack found = null;
                for (int i = 0; i <= 2; i++) {
                    ItemStack itemStack = event.getInventory().getItem(i);
                    if (itemStack != null && itemStack.getType() == Material.POTION) {
                        found = itemStack;
                        break;
                    }
                }

                if (found == null) {
                    event.setCancelled(true);
                    return;
                }

                Potion potion = Potion.fromItemStack(found);
                PotionType potionType = potion.getType();

                if (nether.getLevelPotions().get(potionType) < 2) {
                    event.setCancelled(true);
                }
                return;
            }

            if (splash) {
                ItemStack found = null;
                for (int i = 0; i <= 2; i++) {
                    ItemStack itemStack = event.getInventory().getItem(i);
                    if (itemStack != null && itemStack.getType() == Material.POTION) {
                        found = itemStack;
                        break;
                    }
                }

                if (found == null) {
                    event.setCancelled(true);
                    return;
                }

                Potion potion = Potion.fromItemStack(found);
                PotionType potionType = potion.getType();
                if (!nether.getSplashPotions().get(potionType)) {
                    event.setCancelled(true);
                }
                return;
            }

            PotionType potionType = EngineConfigurationNether.POTION_RECIPES.get(newItemType);
            if (potionType == null) {
                if (newItemType == Material.POTION) {
                    return;
                }

                event.setCancelled(true);
                return;
            }

            int maxLevel = nether.getLevelPotions().get(potionType);
            if (maxLevel == 0) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBrewDrag(InventoryDragEvent event) {
        if (event.getInventory().getType() != InventoryType.BREWING) {
            return;
        }

        if (event.getInventorySlots().contains(3)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBrew(BrewEvent event) {
        GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();
        ConfigurationNether nether = gameConfiguration.getNether();

        BrewerInventory inventory = event.getContents();

        for (ItemStack item : inventory.getContents()) {
            if (item == null || item.getType() != Material.POTION) {
                continue;
            }

            Potion potion = Potion.fromItemStack(item);
            if (potion.getType() == PotionType.WATER) {
                continue;
            }

            int maxLevel = nether.getLevelPotions().get(potion.getType());
            if (maxLevel <= 0) {
                event.setCancelled(true);
                break;
            }

            if (potion.isSplash() && !nether.isSplashEnabled(potion.getType())) {
                event.setCancelled(true);
                break;
            }

            if (potion.getLevel() > maxLevel) {
                event.setCancelled(true);
                break;
            }
        }
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        ItemStack stack = event.getItem();

        if (stack.getType() != Material.POTION) {
            return;
        }

        Potion potion = Potion.fromItemStack(stack);
        if (potion.getType() == PotionType.WATER) {
            return;
        }

        GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();
        ConfigurationNether nether = gameConfiguration.getNether();
        String potionName = EffectUtils.TYPE_TO_NAME.get(potion.getType().getEffectType());

        int level = nether.getLevelPotions().get(potion.getType());
        if (level <= 0) {
            event.setCancelled(true);
            player.sendMessage(CC.error("§cLes potions de §4" + potionName + " §csont désactivées."));
            return;
        }

        if (potion.getLevel() > level) {
            event.setCancelled(true);
            player.sendMessage(CC.error("§cLes potions de §4" + potionName + " §cdu niveau §4" + potion.getLevel() + " §csont désactivées."));
        }
    }

    @EventHandler
    public void onSplash(PotionSplashEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        Potion splashPotion = Potion.fromItemStack(event.getPotion().getItem());
        if (splashPotion.getType() == PotionType.WATER) {
            return;
        }

        GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();
        ConfigurationNether nether = gameConfiguration.getNether();

        String potionName = EffectUtils.TYPE_TO_NAME.get(splashPotion.getType().getEffectType());
        int level = nether.getLevelPotions().get(splashPotion.getType());

        if (level <= 0) {
            event.setCancelled(true);
            player.sendMessage(CC.error("§cLes potions de §4" + potionName + " §csont désactivées."));
            return;
        }

        if (splashPotion.getLevel() > level) {
            event.setCancelled(true);
            player.sendMessage(CC.error("§cLes potions de §4" + potionName + " §cdu niveau §4" + splashPotion.getLevel() + " §csont désactivées."));
        }
    }
}