package fr.akiramc.uhc.game.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.server.command.StopCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ip.alt.Alt;
import fr.akiramc.shared.ip.profile.AltProfile;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.ServerHandler;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.GameHostRevivePlayerEvent;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.menu.CoHostsPlayersMenu;
import fr.akiramc.uhc.game.configuration.menu.HostConfigurationMenu;
import fr.akiramc.uhc.game.configuration.menu.enchant.EnchantmentMenu;
import fr.akiramc.uhc.game.start.EngineStartHandler;
import fr.akiramc.uhc.game.start.StartHandler;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.awt.*;
import java.util.*;
import java.util.List;

@RequiredArgsConstructor
@MainCommand(displayName = "Host", names = {"h", "host"}, helpCommand = "help")
public class HostCommand {
    private final GameEngine gameEngine;

    @Command(names = "instantstart", description = "Démarrer la partie instantanément", weight = RankWeight.ADMIN)
    public void instantStart(Player player) {
        if (gameEngine.getGameHandler().getGameState() != GameState.WAITING) {
            player.sendMessage(CC.prefix("§cLa partie a déjà commencé.", CC.UHC_PREFIX));
            return;
        }

        EngineStartHandler startHandler = gameEngine.getGameHandler().getStartHandler();
        if (startHandler.isStarting() || gameEngine.getGameHandler().getStartTask() != null) {
            player.sendMessage(CC.prefix("§cLa partie est déjà en cours de démarrage.", CC.UHC_PREFIX));
            return;
        }

        startHandler.startProcess(true);
    }

    @Command(names = "say", description = "Envoyer une annonce")
    @SubCommand(names = "say", description = "Envoyer une annonce", priority = 1)
    public void say(Player player, @Param(name = "message", wildcard = true) String message) {
        if (!gameEngine.getProfileHandler().getProfile(player).hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être host pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        Bukkit.broadcastMessage("§f §f\n§7┃ §e§lHOTE §e" + player.getName() + " §f§l» §f" + message + "\n§f §f");
    }

    @Command(names = "alts", description = "Alts", privateUnlock = true, weight = RankWeight.ADMIN, async = true) // TODO READD
    public void alts(Player sender, @Param(name = "joueur") Player target) {
        Profile targetProfile = API.getProfileHandler().getProfile(target.getUniqueId());
        AltProfile altProfile = API.getIpHandler().loadAltProfile(targetProfile.getUniqueId());

        List<String> names = new ArrayList<>();
        for (Alt alt : altProfile.getAlts()) {
            String name = API.getProfileHandler().getUsername(alt.getTargetId());
            names.add(name);
        }

        sender.sendMessage();
        sender.sendMessage("  §6§lALTS §f§l▎ §fAlts de §e§l" + target.getName() + "§f:");
        if (names.isEmpty()) {
            sender.sendMessage("  §cAucun alt trouvé.");
        } else {
            sender.sendMessage("§e  " + String.join("§7, §e", names));
        }
        sender.sendMessage();
    }

    @Command(names = "kt")
    public void topKills(Player sender) {
        if (gameEngine.getModuleHandler().getCurrentModule().hasRoles()) {
            sender.sendMessage(CC.prefix("§cCette commande n'est pas disponible dans ce mode.", CC.UHC_PREFIX));
            return;
        }

        sender.sendMessage();
        sender.sendMessage("  §6§lUHC §f§l▎ §fTop kills:");

        Map<String, Integer> linkedLeaderboard = new LinkedHashMap<>();
        for (EngineGameProfile profile : gameEngine.getProfileHandler().getProfiles()) {
            if (profile.getKills() <= 0) {
                continue;
            }

            String name = profile.getName();
            linkedLeaderboard.put(name, profile.getKills());
        }

        // sort linkedLeaderboard by value in descending order (top kill = first)
        linkedLeaderboard = linkedLeaderboard.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(25)
                .collect(LinkedHashMap::new,
                        (m, e) -> m.put(e.getKey(), e.getValue()),
                        LinkedHashMap::putAll);
        if (linkedLeaderboard.isEmpty()) {
            sender.sendMessage("  §cAucun joueur n'a de kills.");
        } else {
            int rank = 1;
            for (Map.Entry<String, Integer> entry : linkedLeaderboard.entrySet()) {
                String name = entry.getKey();
                int kills = entry.getValue();
                sender.sendMessage("  §e" + rank + "§f. §a" + name + " §7(§e" + kills + "§7)");
                rank++;
            }
        }

        sender.sendMessage();
    }


    @SubCommand(names = {"op", "add"}, description = "Ajouter un hôte", priority = 2)
    public void addCoHost(CommandSender sender, @Param(name = "joueur") Player target) {
        if (sender instanceof Player player) {
            if (!gameEngine.getProfileHandler().getProfile(player).isMainHost()
                    && !API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().isModerator()) {
                sender.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
                return;
            }
        }
        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
        if (targetProfile.hasHostAccess()) {
            sender.sendMessage(CC.prefix("§cCe joueur possède déjà les permissions d'host.", CC.UHC_PREFIX));
            return;
        }

        sender.sendMessage(CC.prefix("§fTu as ajouté §a" + target.getName() + " §fà la liste des §bco-hosts§f.", CC.UHC_PREFIX));
        gameEngine.getGameHandler().getCoHosts().add(target.getUniqueId());
        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            if (targetProfile.isAlive()) {
                targetProfile.refreshHotbar();
            }
        }
    }

    @SubCommand(names = "remove", description = "Retirer un hôte", priority = 3)
    public void removeCoHost(CommandSender sender, @Param(name = "joueur") Player target) {
        if (sender instanceof Player player) {
            if (!gameEngine.getProfileHandler().getProfile(player).isMainHost()
                    && !API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().isModerator()) {
                sender.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
                return;
            }
        }

        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
        if (targetProfile.isMainHost()) {
            sender.sendMessage(CC.prefix("§cTu ne peux pas retirer l'host principal§c.", CC.UHC_PREFIX));
            return;
        }

        if (!gameEngine.getGameHandler().getCoHosts().contains(target.getUniqueId())) {
            sender.sendMessage(CC.prefix("§cTu n'as pas ajouté ce joueur à la liste des co-hosts.", CC.UHC_PREFIX));
            return;
        }

        sender.sendMessage(CC.prefix("§fTu as retiré §a" + target.getName() + " §fde la liste des §bco-hosts§f.", CC.UHC_PREFIX));
        gameEngine.getGameHandler().getCoHosts().remove(target.getUniqueId());
        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            targetProfile.refreshHotbar();
        }
    }

    @SubCommand(names = "list", description = "Liste des hôtes", priority = 4)
    public void listCoHost(Player player) {
        if (!gameEngine.getProfileHandler().getProfile(player).isMainHost()) {
            player.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new CoHostsPlayersMenu(gameEngine, null));
    }

    @Command(names = "kick", description = "Expulser un joueur")
    @SubCommand(names = "kick", description = "Expulser un joueur", priority = 5)
    public void kick(Player player, @Param(name = "joueur") Player target) {
        if (!gameEngine.getProfileHandler().getProfile(player).hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        target.kickPlayer(CC.prefix("§cTu as été expulsé de la partie par un hôte.", CC.UHC_PREFIX));
        Bukkit.broadcastMessage(CC.prefix("§c" + target.getName() + " a été kick de la partie.", CC.UHC_PREFIX));
    }

    @Command(names = "chat", description = "Rendre ou non le chat muet")
    @SubCommand(names = "chat", description = "Rendre ou non le chat muet", priority = 6)
    public void chat(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        gameEngine.getGameHandler().setChat(!gameEngine.getGameHandler().isChat());
        if (gameEngine.getGameHandler().isChat()) {
            Bukkit.broadcastMessage(CC.prefix("§fLe chat a été §aactivé §fpar §6" + player.getName() + "§f.", CC.UHC_PREFIX));
        } else {
            Bukkit.broadcastMessage(CC.prefix("§fLe chat a été §cdésactivé §fpar §6" + player.getName() + "§f.", CC.UHC_PREFIX));
        }
    }

    @Command(names = "finish", description = "Finaliser l'inventaire de départ")
    public void finish(Player player) {
        if (!gameEngine.getProfileHandler().getProfile(player).hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        UUID playerEditing = gameEngine.getGameHandler().getGameConfiguration().getInventories().getInventoryEditor();
        if (playerEditing == null || !playerEditing.equals(player.getUniqueId())) {
            player.sendMessage(CC.prefix("§cTu dois être en train de modifier un inventaire pour exécuter cette commande.", CC.UHC_PREFIX));
            return;
        }

        gameEngine.getGameHandler().getGameConfiguration().getInventories().setInventoryEditor(null);
        gameEngine.getGameHandler().getGameConfiguration().getInventories().setStartInventory(player.getInventory().getContents());
        gameEngine.getGameHandler().getGameConfiguration().getInventories().setStartArmor(player.getInventory().getArmorContents());

        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);

        profile.teleportToLobby();
        profile.refreshHotbar();

        player.sendMessage(CC.prefix("§fTu as bien §asauvegardé §fl'inventaire de §bdépart§f.", CC.UHC_PREFIX));
    }

    @Command(names = "revive", description = "Ressusciter un joueur")
    @SubCommand(names = "revive", description = "Ressusciter un joueur", priority = 7)
    public void revive(Player player, @Param(name = "joueur") Player target) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        if (gameEngine.getGameHandler().getPlayers().contains(target.getUniqueId())) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + target.getName() + " §cest déjà en vie.", CC.UHC_PREFIX));
            return;
        }

        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
        if (targetProfile.getDeathLocation() == null || targetProfile.getDeathInventory() == null || targetProfile.getDeathArmor() == null) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + target.getName() + " §cn'est pas mort.", CC.UHC_PREFIX));
            return;
        }

        Profile apiProfile = API.getProfileHandler().getProfile(target.getUniqueId());
        if (apiProfile.getStaff().isStaff()) {
            player.sendMessage(CC.prefix("§cTu ne peux pas revive un membre du staff.", CC.UHC_PREFIX));
            return;
        }

        target.setGameMode(GameMode.SURVIVAL);

        targetProfile.getDeathLocation().getWorld().getNearbyEntities(targetProfile.getDeathLocation(), 10, 10, 10)
                .stream().filter(entity -> entity instanceof Item || entity instanceof ExperienceOrb).forEach(Entity::remove);
        targetProfile.setOfflineRemainingTime(20 * 60);

        target.teleport(targetProfile.getDeathLocation());
        target.getInventory().setContents(targetProfile.getDeathInventory());
        target.getInventory().setArmorContents(targetProfile.getDeathArmor());

        target.setLevel(targetProfile.getLevel());
        target.setExp(targetProfile.getExperience());
        target.setTotalExperience(targetProfile.getTotalExperience());

        gameEngine.getGameHandler().getPlayers().add(target.getUniqueId());
        Bukkit.broadcastMessage(CC.prefix("§fLe joueur §a" + target.getName() + " §fa été revive par §6" + player.getName() + "§f.", CC.UHC_PREFIX));

        Bukkit.getPluginManager().callEvent(new GameHostRevivePlayerEvent(target, targetProfile));
    }

    @Command(names = "heal", description = "Soigner un ou des joueurs")
    @SubCommand(names = "heal", description = "Soigner un joueur ou tous les joueurs", priority = 8)
    public void heal(Player player, @Param(name = "joueur", completePlayers = true, baseValue = "all") String pseudo) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        if (pseudo.equalsIgnoreCase("all")) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                onlinePlayer.setSaturation(20);
                onlinePlayer.setFoodLevel(20);
                onlinePlayer.setHealth(onlinePlayer.getMaxHealth());
            }

            Bukkit.broadcastMessage(CC.prefix("§fTous les joueurs ont été §asoignés §fpar §e" + player.getName() + "§f.", CC.UHC_PREFIX));

        } else {
            if (!gameEngine.getGameHandler().isPrivateServer()) {
                player.sendMessage(CC.prefix("§cTu peux seulement heal tous les joueurs en dehors d'une partie privée.", CC.UHC_PREFIX));
                return;
            }

            Player target = Bukkit.getPlayer(pseudo);
            if (target == null) {
                player.sendMessage(CC.prefix("§cLe joueur §4" + pseudo + " §cn'est pas connecté.", CC.UHC_PREFIX));
                return;
            }

            target.setSaturation(20);
            target.setFoodLevel(20);
            target.setHealth(target.getMaxHealth());
            target.sendMessage(CC.prefix("§fVous avez été §dsoigné §fpar §e" + player.getName() + "§f.", CC.UHC_PREFIX));
            player.sendMessage(CC.prefix("§fVous avez §dsoigné §e" + target.getName() + "§f.", CC.UHC_PREFIX));
        }
    }

    @SubCommand(names = "give", description = "Donner un item", priority = 9)
    public void onCommand(Player player, @Param(name = "item") Material material, @Param(name = "amount", baseValue = "1") int amount,
                          @Param(name = "data", baseValue = "0") int data) {
        if (!gameEngine.getProfileHandler().getProfile(player).hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        ItemStack item = new ItemStack(material, amount, (short) data);

        TextComponent textComponent = new TextComponent(CC.prefix("§fL'§eHôte §fvient de give un item §7(§e" +
                CraftItemStack.asNMSCopy(new ItemStack(material)).getName()
                + " §7x§a" + amount + "§7)", CC.UHC_PREFIX));
        HoverEvent hoverEvent = new HoverEvent(HoverEvent.Action.SHOW_ITEM, new BaseComponent[]{
                new TextComponent(CraftItemStack.asNMSCopy(item).save(new NBTTagCompound()).toString())
        });
        textComponent.setHoverEvent(hoverEvent);
        for (UUID uuid : gameEngine.getGameHandler().getPlayers()) {
            if (Bukkit.getPlayer(uuid) == null) {
                continue;
            }

            Player target = Bukkit.getPlayer(uuid);
            target.spigot().sendMessage(textComponent);
            target.getInventory().addItem(new ItemStack(item));
        }
    }

    @Command(names = "force", description = "Permet de forcer un timer")
    @SubCommand(names = "force", description = "Permet de forcer un timer", priority = 10)
    public void force(Player sender, @Param(name = "timer", tabCompleteFlags = {"pvp", "mur", "roles", "invincibility"}) String timer) {
        if (gameEngine.getGameHandler().getGameState() != GameState.PLAYING) {
            sender.sendMessage(CC.prefix("§cTu ne peux pas faire cette commande en dehors de la partie.", CC.UHC_PREFIX));
            return;
        }

        if (!gameEngine.getProfileHandler().getProfile(sender).hasHostAccess()) {
            sender.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        switch (timer.toLowerCase()) {
            case "pvp" -> {
                if (!Timers.PVP.isLoading() || Timers.PVP.getCustomTimer().getTimer() < 10) {
                    sender.sendMessage(CC.prefix("§cLe PvP est déjà activé.", CC.UHC_PREFIX));
                    break;
                }
                Bukkit.broadcastMessage(CC.prefix("§fActivation du §cPvP §fdans §a10 §fsecondes.", CC.UHC_PREFIX));
                Timers.PVP.getCustomTimer().setTimer(10);
            }
            case "mur" -> {
                if (!Timers.BORDER.isLoading() || Timers.BORDER.getCustomTimer().getTimer() < 10) {
                    sender.sendMessage(CC.prefix("§cLa bordure est déjà activée.", CC.UHC_PREFIX));
                    break;
                }
                Bukkit.broadcastMessage(CC.prefix("§fActivation de la §eBordure §fdans §a10 §fsecondes.", CC.UHC_PREFIX));
                Timers.BORDER.getCustomTimer().setTimer(10);
            }
            case "roles" -> {
                if (!Timers.ROLES.isLoading() || Timers.ROLES.getCustomTimer().getTimer() < 10) {
                    sender.sendMessage(CC.prefix("§cLes rôles ont déjà été distribués.", CC.UHC_PREFIX));
                    break;
                }
                sender.sendMessage(CC.prefix("§fAnnonce des §eRôles §fdans §a10 §fsecondes.", CC.UHC_PREFIX));
                Timers.ROLES.getCustomTimer().setTimer(10);
            }
            case "invincibility" -> {
                if (!Timers.INVINCIBILITY.isLoading() || Timers.INVINCIBILITY.getCustomTimer().getTimer() < 3) {
                    sender.sendMessage(CC.prefix("§cL'invincibilité est déjà activée.", CC.UHC_PREFIX));
                    break;
                }
                Bukkit.broadcastMessage(CC.prefix("§fActivation de l'§eInvincibilité §fdans §a10 §fsecondes.", CC.UHC_PREFIX));
                Timers.INVINCIBILITY.getCustomTimer().setTimer(3);
            }
            default -> sender.sendMessage(CC.prefix("§cImpossible de trouver le timer §4" + timer + "§c.", CC.UHC_PREFIX));
        }
    }

    @SubCommand(names = "enchant", description = "Permet d'enchanter un item", priority = 11)
    public void enchant(Player sender) {
        UUID playerEditing = gameEngine.getGameHandler().getGameConfiguration().getInventories().getInventoryEditor();
        if (!(playerEditing != null && playerEditing.equals(sender.getUniqueId()))) {
            sender.sendMessage(CC.prefix("§cTu dois être en train de modifier un inventaire pour exécuter cette commande.", CC.UHC_PREFIX));
            return;
        }

        ItemStack itemStack = sender.getItemInHand();
        if (itemStack == null || itemStack.getType() == Material.AIR || Arrays.stream(Enchantment.values())
                .noneMatch(enchantment -> enchantment.canEnchantItem(itemStack))) {
            sender.sendMessage(CC.prefix("§cTu dois tenir un item enchantable dans ta main.", CC.UHC_PREFIX));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new EnchantmentMenu(gameEngine));
    }

    @SubCommand(names = "config", description = "Ouvrir le menu de configuration", priority = 12)
    public void config(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new HostConfigurationMenu(gameEngine));
    }

    @Command(names = "latescatter", description = "Ajouter un joueur à la partie")
    @SubCommand(names = {"scatter", "latescatter"}, description = "Ajouter un joueur à la partie", priority = 13)
    public void scatter(Player sender, @Param(name = "joueur") Player target) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(sender);
        if (!profile.hasHostAccess()) {
            sender.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        Profile apiProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        EngineGameHandler gameHandler = gameEngine.getGameHandler();
        GameState gameState = gameHandler.getGameState();

        if (gameState != GameState.PLAYING) {
            sender.sendMessage(CC.prefix("§cTu ne peux pas faire cette commande en dehors de la partie.", CC.UHC_PREFIX));
            return;
        }

        if (!Timers.PVP.isLoading() && !apiProfile.getRanks().hasPermission(RankWeight.ADMIN)) {
            sender.sendMessage(CC.prefix("§cVous ne pouvez pas scatter un joueur après le PvP.", CC.UHC_PREFIX));
            return;
        }

        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);

        if (targetProfile.isAlive() || !gameHandler.getSpectators().contains(target.getUniqueId())) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + target.getName() + " §cest déjà en vie.", CC.UHC_PREFIX));
            return;
        }

        targetProfile.handleScatter();
        Bukkit.broadcastMessage(CC.prefix("§fLe joueur §a" + target.getName() + " §fa été ajouté à la partie par §6" + sender.getName() + "§f.", CC.UHC_PREFIX));
    }

    @SubCommand(names = "stop", description = "Fermer la partie", priority = 14)
    public void stopGame(Player player) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
        if (!gameProfile.isMainHost()) {
            player.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        if (gameEngine.getGameHandler().getGameState() == GameState.PLAYING) {
            player.sendMessage(CC.prefix("§cTu ne peux pas arrêter une partie en cours.", CC.UHC_PREFIX));
            return;
        }

        Bukkit.getOnlinePlayers().forEach(target -> target.kickPlayer("§cArrêt du serveur..."));

        ServerHandler serverHandler = API.getServerHandler();
        serverHandler.setStopped(true);
        serverHandler.removeServer(Bukkit.getIp(), Bukkit.getPort());

        player.getServer().shutdown();
    }

    @SubCommand(names = "refill", description = "Refill les items du rôle", priority = 15, disableHelp = true)
    public void refillItem(Player player, @Param(name = "joueur", completePlayers = true) String targetName) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être hôte pour effectuer cette commande.", CC.UHC_PREFIX));
            return;
        }

        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(targetName);
        if (targetProfile == null) {
            player.sendMessage(CC.error("Le joueur §4" + targetName + " §cne s'est jamais connecté."));
            return;
        }

        Role role = targetProfile.getRole();
        if (role == null) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + targetProfile.getName() + " §cn'a pas de rôle.", CC.UHC_PREFIX));
            return;
        }

        List<ItemPower> powers = role.getPowers().stream()
                .filter(power -> power instanceof ItemPower)
                .map(power -> (ItemPower) power)
                .filter(itemPower -> itemPower.isGiven() && itemPower.isGive() && itemPower.first(targetProfile.getPlayer()) == -1)
                .toList();

        if (powers.isEmpty()) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + targetProfile.getName() + " §cn'a pas d'item à refill.", CC.UHC_PREFIX));
            return;
        }

        powers.forEach(itemPower -> itemPower.setGiven(false));
        player.sendMessage(CC.prefix("§fLes §bitems§f du joueur §a" + targetProfile.getName() + " §font été refill.", CC.UHC_PREFIX));
        Player target = targetProfile.getPlayer();
        if (target != null) {
            target.sendMessage(CC.error("Tu peux utiliser §4/claim §cpour récupérer tes items."));
        }
    }
}
