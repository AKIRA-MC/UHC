package fr.akiramc.uhc.game.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.server.command.StopCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.server.ServerHandler;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.GameHostRevivePlayerEvent;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.menu.CoHostsPlayersMenu;
import fr.akiramc.uhc.game.configuration.menu.HostConfigurationMenu;
import fr.akiramc.uhc.game.configuration.menu.enchant.EnchantmentMenu;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.game.timer.Timers;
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

import java.util.Arrays;
import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(displayName = "Host", names = {"h", "host"}, description = "Commandes de host", helpCommand = "help")
public class HostCommand {
    private final GameEngine gameEngine;

    @Command(names = "say", description = "Envoyer une annonce")
    @SubCommand(names = "say", description = "Envoyer une annonce", priority = 1)
    public void say(Player player, @Param(name = "message", wildcard = true) String message) {
        if (!gameEngine.getProfileHandler().getProfile(player).hasHostAccess()) {
            player.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        Bukkit.broadcastMessage("§f §f\n§f┃ §e§lHOTE " + player.getName() + " §8» §f" + message + "\n§f §f");
    }

    @SubCommand(names = "add", description = "Ajouter un hôte", priority = 2)
    public void addCoHost(CommandSender sender, @Param(name = "joueur") Player target) {
        if (sender instanceof Player player) {
            if (!gameEngine.getProfileHandler().getProfile((Player) sender).isMainHost()
                    && !API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().isModerator()) {
                sender.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
                return;
            }
        }
        if (gameEngine.getGameHandler().getCoHosts().contains(target.getUniqueId())) {
            sender.sendMessage(CC.error("Ce joueur est déjà hôte."));
            return;
        }

        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
            if (targetProfile.isAlive()) {
                targetProfile.refreshHotbar();
            }
        }

        gameEngine.getGameHandler().getCoHosts().add(target.getUniqueId());
        sender.sendMessage(CC.prefix("§fVous avez ajouté §a" + target.getName() + " §fà la liste des hôtes."));
        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            gameEngine.getProfileHandler().getProfile(target).refreshHotbar();
        }
    }

    @SubCommand(names = "remove", description = "Retirer un hôte", priority = 3)
    public void removeCoHost(Player player, @Param(name = "joueur") Player target) {
        if (!gameEngine.getProfileHandler().getProfile(player).isMainHost()) {
            player.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        if (!gameEngine.getGameHandler().getCoHosts().contains(target.getUniqueId())) {
            player.sendMessage(CC.error("Ce joueur n'est pas hôte."));
            return;
        }

        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
            targetProfile.refreshHotbar();
        }
        gameEngine.getGameHandler().getCoHosts().remove(target.getUniqueId());
        player.sendMessage(CC.prefix("§fVous avez retiré §a" + target.getName() + " §fde la liste des hôtes."));
        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            gameEngine.getProfileHandler().getProfile(target).refreshHotbar();
        }
    }

    @SubCommand(names = "list", description = "Liste des hôtes", priority = 4)
    public void listCoHost(Player player) {
        if (!gameEngine.getProfileHandler().getProfile(player).isMainHost()) {
            player.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new CoHostsPlayersMenu(gameEngine, null));
    }

    @Command(names = "kick", description = "Expulser un joueur")
    @SubCommand(names = "kick", description = "Expulser un joueur", priority = 5)
    public void kick(Player player, @Param(name = "joueur") Player target) {
        if (!gameEngine.getProfileHandler().getProfile(player).hasHostAccess()) {
            player.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        target.kickPlayer(CC.prefix("§cVous avez été kick de la partie."));
        Bukkit.broadcastMessage(CC.prefix("§c" + target.getName() + " a été kick de la partie."));
    }

    @Command(names = "chat", description = "Rendre ou non le chat muet")
    @SubCommand(names = "chat", description = "Rendre ou non le chat muet", priority = 6)
    public void chat(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        gameEngine.getGameHandler().setChat(!gameEngine.getGameHandler().isChat());
        if (gameEngine.getGameHandler().isChat()) {
            Bukkit.broadcastMessage(CC.prefix("§fLe chat a été §aactivé §fpar §e" + player.getName() + "§f."));
        } else {
            Bukkit.broadcastMessage(CC.prefix("§fLe chat a été §cdésactivé §fpar §e" + player.getName() + "§f."));
        }
    }

    @Command(names = "finish", description = "Finaliser l'inventaire de départ")
    public void finish(Player player) {
        if (!gameEngine.getProfileHandler().getProfile(player).hasHostAccess()) {
            player.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        UUID playerEditing = gameEngine.getGameHandler().getGameConfiguration().getInventories().getInventoryEditor();
        if (playerEditing == null || !playerEditing.equals(player.getUniqueId())) {
            player.sendMessage(CC.error("Aucun inventaire n'est en cours d'édition."));
            return;
        }

        gameEngine.getGameHandler().getGameConfiguration().getInventories().setInventoryEditor(null);
        gameEngine.getGameHandler().getGameConfiguration().getInventories().setStartInventory(player.getInventory().getContents());
        gameEngine.getGameHandler().getGameConfiguration().getInventories().setStartArmor(player.getInventory().getArmorContents());

        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);

        profile.teleportToLobby();
        profile.refreshHotbar();

        player.sendMessage(CC.prefix("§fVous avez §asauvegardé §fl'inventaire de départ."));
    }

    @Command(names = "revive", description = "Ressusciter un joueur")
    @SubCommand(names = "revive", description = "Ressusciter un joueur", priority = 7)
    public void revive(Player player, @Param(name = "joueur") Player target) {
        if (gameEngine.getGameHandler().getPlayers().contains(target.getUniqueId())) {
            player.sendMessage(CC.error("Ce joueur n'est pas mort."));
            return;
        }

        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
        if (targetProfile.getDeathLocation() == null || targetProfile.getDeathInventory() == null || targetProfile.getDeathArmor() == null) {
            player.sendMessage(CC.error("Ce joueur n'est pas mort."));
            return;
        }

        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        Profile apiProfile = API.getProfileHandler().getProfile(target.getUniqueId());
        if (apiProfile.getStaff().isStaff()) {
            player.sendMessage(CC.error("Vous ne pouvez pas revive un membre du staff."));
            return;
        }

        target.setGameMode(GameMode.SURVIVAL);

        targetProfile.getDeathLocation().getWorld().getNearbyEntities(targetProfile.getDeathLocation(), 10, 10, 10)
                .stream()
                .filter(entity -> entity instanceof Item || entity instanceof ExperienceOrb)
                .forEach(Entity::remove);
        targetProfile.setOfflineRemainingTime(20 * 60);

        target.teleport(targetProfile.getDeathLocation());
        target.getInventory().setContents(targetProfile.getDeathInventory());
        target.getInventory().setArmorContents(targetProfile.getDeathArmor());

        target.setLevel(targetProfile.getLevel());
        target.setExp(targetProfile.getExperience());
        target.setTotalExperience(targetProfile.getTotalExperience());

        gameEngine.getGameHandler().getPlayers().add(target.getUniqueId());
        Bukkit.broadcastMessage(CC.prefix("§fLe joueur §a" + target.getName() + " §fa été revive par §a" + player.getName() + "§f."));

        Bukkit.getPluginManager().callEvent(new GameHostRevivePlayerEvent(target, targetProfile));
    }

    @Command(names = "heal", description = "Soigner un joueur ou tous les joueurs")
    @SubCommand(names = "heal", description = "Soigner un joueur ou tous les joueurs", priority = 8)
    public void heal(Player player, @Param(name = "joueur", completePlayers = true, baseValue = "all") String pseudo) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        if (pseudo.equalsIgnoreCase("all")) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                onlinePlayer.setSaturation(20);
                onlinePlayer.setFoodLevel(20);
                onlinePlayer.setHealth(onlinePlayer.getMaxHealth());
            }

            Bukkit.broadcastMessage(CC.prefix("§fTous les joueurs ont été §asoignés §fpar §e" + player.getName() + "§f."));

        } else {
            if (!gameEngine.getGameHandler().isPrivateServer()) {
                player.sendMessage(CC.error("Vous ne pouvez pas heal un joueur en dehors d'une partie privée."));
                return;
            }

            Player target = Bukkit.getPlayer(pseudo);
            if (target == null) {
                player.sendMessage(CC.error("Ce joueur n'est pas connecté."));
                return;
            }

            target.setSaturation(20);
            target.setFoodLevel(20);
            target.setHealth(target.getMaxHealth());
            target.sendMessage(CC.prefix("§fVous avez été §dsoigné §fpar §e" + player.getName() + "§f."));
            player.sendMessage(CC.prefix("§fVous avez §dsoigné §e" + target.getName() + "§f."));
        }
    }

    @SubCommand(names = "give", description = "Donner un item", priority = 9)
    public void onCommand(Player player, @Param(name = "item") Material material, @Param(name = "amount", baseValue = "1") int amount,
                          @Param(name = "data", baseValue = "0") int data) {
        if (!gameEngine.getProfileHandler().getProfile(player).hasHostAccess()) {
            player.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        ItemStack item = new ItemStack(material, amount, (short) data);

        TextComponent textComponent = new TextComponent(CC.prefix("§fL'§eHôte §fvient de give un item §8(§e" +
                CraftItemStack.asNMSCopy(new ItemStack(material)).getName()
                + " §8x§a" + amount + "§8)"));
        HoverEvent hoverEvent = new HoverEvent(HoverEvent.Action.SHOW_ITEM, new BaseComponent[]{
                new TextComponent(CraftItemStack.asNMSCopy(item).save(new NBTTagCompound()).toString())
        });
        textComponent.setHoverEvent(hoverEvent);
        for (UUID uuid : gameEngine.getGameHandler().getPlayers()) {
            if (Bukkit.getPlayer(uuid) == null)
                continue;

            Player target = Bukkit.getPlayer(uuid);
            target.spigot().sendMessage(textComponent);
            target.getInventory().addItem(new ItemStack(item));
        }
    }

    @Command(names = "force", description = "Permet de forcer un timer")
    @SubCommand(names = "force", description = "Permet de forcer un timer", priority = 10)
    public void force(Player sender, @Param(name = "timer", tabCompleteFlags = {"pvp", "mur", "roles"}) String timer) {
        if (gameEngine.getGameHandler().getGameState() != GameState.PLAYING) {
            sender.sendMessage(CC.error("Vous ne pouvez pas forcer un timer en dehors d'une partie."));
            return;
        }

        if (!gameEngine.getProfileHandler().getProfile(sender).hasHostAccess()) {
            sender.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        switch (timer.toLowerCase()) {
            case "pvp" -> {
                if (!Timers.PVP.isLoading() || Timers.PVP.getCustomTimer().getTimer() < 10) {
                    sender.sendMessage(CC.error("Le PvP est déjà activé."));
                    break;
                }
                Bukkit.broadcastMessage(CC.prefix("§fActivation du §cPvP §fdans §a10 §fsecondes."));
                Timers.PVP.getCustomTimer().setTimer(10);
            }
            case "mur" -> {
                if (!Timers.BORDER.isLoading() || Timers.BORDER.getCustomTimer().getTimer() < 10) {
                    sender.sendMessage(CC.error("La bordure est déjà activée."));
                    break;
                }
                Bukkit.broadcastMessage(CC.prefix("§fActivation de la §eBordure §fdans §a10 §fsecondes."));
                Timers.BORDER.getCustomTimer().setTimer(10);
            }
            case "roles" -> {
                if (!Timers.ROLES.isLoading() || Timers.ROLES.getCustomTimer().getTimer() < 10) {
                    sender.sendMessage(CC.error("Les rôles ont déjà été distribués."));
                    break;
                }
                sender.sendMessage(CC.prefix("§fAnnonce des §eRôles §fdans §a10 §fsecondes."));
                Timers.ROLES.getCustomTimer().setTimer(10);
            }
            default -> sender.sendMessage(CC.error("Ce timer n'existe pas."));
        }
    }

    @SubCommand(names = "enchant", description = "Permet d'enchanter un item", priority = 11)
    public void enchant(Player sender) {
        UUID playerEditing = gameEngine.getGameHandler().getGameConfiguration().getInventories().getInventoryEditor();
        if (!(playerEditing != null && playerEditing.equals(sender.getUniqueId()))) {
            sender.sendMessage(CC.error("Vous devez être en train de modifier un inventaire pour exécuter cette commande."));
            return;
        }

        ItemStack itemStack = sender.getItemInHand();
        if (itemStack == null || itemStack.getType() == Material.AIR || Arrays.stream(Enchantment.values())
                .noneMatch(enchantment -> enchantment.canEnchantItem(itemStack))) {
            sender.sendMessage(CC.error("Vous ne pouvez pas enchant cet item."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new EnchantmentMenu(gameEngine));
    }

    @SubCommand(names = "config", description = "Ouvrir le menu de configuration", priority = 12)
    public void config(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new HostConfigurationMenu(gameEngine));
    }

    @Command(names = "latescatter", description = "Ajouter un joueur à la partie")
    @SubCommand(names = {"scatter", "latescatter"}, description = "Ajouter un joueur à la partie", priority = 13)
    public void scatter(Player sender, @Param(name = "joueur") Player target) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(sender);
        if (!profile.hasHostAccess()) {
            sender.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        EngineGameHandler gameHandler = gameEngine.getGameHandler();
        GameState gameState = gameHandler.getGameState();

        if (gameState != GameState.PLAYING) {
            sender.sendMessage(CC.error("Vous ne pouvez pas faire cette commande en dehors de la partie."));
            return;
        }

        if (!Timers.PVP.isLoading()) {
            sender.sendMessage(CC.error("Vous ne pouvez pas §lajouter§c de joueur après l'activation du §lPvP§c."));
            return;
        }

        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);

        if (targetProfile.isAlive() || !gameHandler.getSpectators().contains(target.getUniqueId())) {
            sender.sendMessage(CC.error("Ce joueur est déjà dans la partie."));
            return;
        }

        targetProfile.handleScatter();
        Bukkit.broadcastMessage(CC.prefix("§fLe joueur §a" + target.getName() + " §fa été ajouté à la partie par §e" + sender.getName() + "§f."));
    }

    @SubCommand(names = "stop", description = "Fermer la partie", priority = 14)
    public void stopGame(Player player) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
        if (!gameProfile.isMainHost()) {
            player.sendMessage(CC.error("Vous devez être l'hôte de la partie."));
            return;
        }

        /*if (gameEngine.getGameHandler().getGameState() == GameState.PLAYING && !gameEngine.getGameHandler().getWinHandler().isWon()) {
            player.sendMessage(CC.error("Vous ne pouvez pas arrêter la partie en cours."));
            return;
        }*/

        Bukkit.getOnlinePlayers().forEach(target -> target.kickPlayer("§cArrêt du serveur..."));

        API.getExecutorService().execute(StopCommand::uploadLogs);

        ServerHandler serverHandler = API.getServerHandler();
        serverHandler.setStopped(true);
        serverHandler.removeServer(Bukkit.getPort());

        player.getServer().shutdown();
    }
}
