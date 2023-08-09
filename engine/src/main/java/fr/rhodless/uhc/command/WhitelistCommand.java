package fr.rhodless.uhc.command;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.command.annotations.MainCommand;
import fr.rhodless.bukkit.command.annotations.Param;
import fr.rhodless.bukkit.command.annotations.SubCommand;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.menu.host.WhitelistPlayersMenu;
import fr.rhodless.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@RequiredArgsConstructor
@MainCommand(displayName = "Whitelist", names = {"whitelist", "wl"}, helpCommand = "help", description = "Commandes de whitelist")
public class WhitelistCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = "add", description = "Ajouter un joueur à la whitelist")
    public void addToWhitelist(Player player, @Param(name = "joueur") String target) {
        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess() && !player.isOp()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        if (GameAPI.getGameHandler().isWhitelisted(target)) {
            player.sendMessage(CC.error("Ce joueur est déjà whitelisté."));
            return;
        }

        GameAPI.getGameHandler().getWhitelistedPlayers().add(target);
        player.sendMessage(CC.prefix("§fVous avez ajouté §a" + target + " §fà la whitelist."));
    }

    @SubCommand(names = "remove", description = "Retirer un joueur de la whitelist")
    public void removeFromWhitelist(Player player, @Param(name = "joueur") String target) {
        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        if (!GameAPI.getGameHandler().isWhitelisted(target)) {
            player.sendMessage(CC.error("Ce joueur n'est pas whitelisté."));
            return;
        }

        GameAPI.getGameHandler().getWhitelistedPlayers().remove(target);
        player.sendMessage(CC.prefix("§fVous avez retiré §a" + target + " §fde la whitelist."));
    }

    @SubCommand(names = "list", description = "Liste des joueurs whitelistés")
    public void listWhitelisted(Player player) {
        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new WhitelistPlayersMenu(null));
    }

    @SubCommand(names = "clear", description = "Vider la whitelist")
    public void clearWhitelist(Player player) {
        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        GameAPI.getGameHandler().getWhitelistedPlayers().clear();
        player.sendMessage(CC.prefix("§fLa whitelist a été vidée avec §asuccès§f."));
    }

    @SubCommand(names = "off", description = "Whitelist off")
    public void disableWhitelist(CommandSender sender) {
        GameAPI.getGameHandler().getGameConfiguration().setWhitelist(false);
        sender.sendMessage(CC.prefix("§fLa §awhitelist §fa été désactivée."));
    }

    @SubCommand(names = "setup", description = "Processus d'ajout de joueurs à la whitelist")
    public void setupWhitelist(Player player) {
        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        if (GameAPI.getGameHandler().getWhitelistSetup().contains(player.getUniqueId())) {
            GameAPI.getGameHandler().getWhitelistSetup().remove(player.getUniqueId());
            player.sendMessage(CC.prefix("§fVous avez §aquitté§f le processus d'ajout de joueurs à la §awhitelist§f."));
            return;
        }

        GameAPI.getGameHandler().getWhitelistSetup().add(player.getUniqueId());
        player.sendMessage(CC.prefix("§fEnvoyez un pseudo dans le §achat §fpour l'ajouter à la §awhitelist§f. §f§o(Vous pouvez rajouter plusieurs pseudos dans un seul message en les séparant par un espace)"));
        player.sendMessage(CC.prefix("§fUtilisez §e/wl setup §fpour quitter le processus."));
    }
}
