package fr.akiramc.uhc.game.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.menu.WhitelistPlayersMenu;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
@MainCommand(displayName = "Whitelist", names = {"whitelist", "wl"}, helpCommand = "help", description = "Commandes de whitelist")
public class WhitelistCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = "add", description = "Ajouter un joueur à la whitelist")
    public void addToWhitelist(Player player, @Param(name = "joueur", wildcard = true) String target) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess() && !API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().isModerator()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        for (String s : target.split(" ")) {
            if (gameEngine.getGameHandler().isWhitelisted(s)) {
                player.sendMessage(CC.error("Le joueur §4" + s + " §cest déjà whitelisté."));
                return;
            }

            gameEngine.getGameHandler().getWhitelistedPlayers().add(s);
            player.sendMessage(CC.prefix("§fVous avez ajouté §a" + s + " §fà la whitelist."));
        }
    }

    @SubCommand(names = "remove", description = "Retirer un joueur de la whitelist")
    public void removeFromWhitelist(Player player, @Param(name = "joueur") String target) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        if (!gameEngine.getGameHandler().isWhitelisted(target)) {
            player.sendMessage(CC.error("Ce joueur n'est pas whitelisté."));
            return;
        }

        gameEngine.getGameHandler().getWhitelistedPlayers().remove(target);
        player.sendMessage(CC.prefix("§fVous avez retiré §a" + target + " §fde la whitelist."));
    }

    @SubCommand(names = "list", description = "Liste des joueurs whitelistés")
    public void listWhitelisted(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new WhitelistPlayersMenu(gameEngine, null));
    }

    @SubCommand(names = "clear", description = "Vider la whitelist")
    public void clearWhitelist(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        gameEngine.getGameHandler().getWhitelistedPlayers().clear();
        player.sendMessage(CC.prefix("§fLa whitelist a été vidée avec §asuccès§f."));
    }

    @SubCommand(names = "off", description = "Whitelist off")
    public void disableWhitelist(CommandSender sender) {
        gameEngine.getGameHandler().getGameConfiguration().setWhitelist(false);
        sender.sendMessage(CC.prefix("§fLa §awhitelist §fa été désactivée."));
    }

    @SubCommand(names = "setup", description = "Processus d'ajout de joueurs à la whitelist")
    public void setupWhitelist(Player player) {
        player.sendMessage(CC.error("Fonctionnalité temporairement désactivée."));
    }
}
