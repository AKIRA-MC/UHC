package fr.rhodless.uhc.command;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.command.annotations.MainCommand;
import fr.rhodless.bukkit.command.annotations.Param;
import fr.rhodless.bukkit.command.annotations.SubCommand;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.EngineGameHandler;
import fr.rhodless.uhc.game.state.GameState;
import fr.rhodless.uhc.menu.player.SpectatorViewPlayersCommand;
import fr.rhodless.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.GameMode;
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
@MainCommand(displayName = "Spectateur", names = "spec", helpCommand = "help", description = "Commandes de spectateurs")
public class SpectatorCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = "viewplayers", description = "Affiche la liste des joueurs")
    public void viewPlayers(Player sender) {
        if (GameAPI.getGameHandler().getGameState() != GameState.PLAYING) {
            sender.sendMessage(CC.error("Vous ne pouvez pas faire cette commande en dehors d'une partie."));
            return;
        }

        GameProfile profile = GameAPI.getProfileHandler().getProfile(sender);
        if (profile.isAlive()) {
            sender.sendMessage(CC.error("Vous devez être spectateur pour faire cette commande."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new SpectatorViewPlayersCommand(profile.isOnlyShowAlivePlayersSpectatorMenu()));
    }

    @SubCommand(names = "add", description = "Ajouter un spectateur")
    public void addSpectator(Player player, @Param(name = "target") Player target) {
        if (!GameAPI.getProfileHandler().getProfile(player).hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        GameProfile targetProfile = GameAPI.getProfileHandler().getProfile(target);
        EngineGameHandler gameHandler = GameEngine.getInstance().getGameHandler();

        gameHandler.getWaitingSpectators().add(target.getUniqueId());
        gameHandler.getPlayers().remove(target.getUniqueId());
        targetProfile.clearInventory();

        target.setGameMode(GameMode.SPECTATOR);
    }
}
