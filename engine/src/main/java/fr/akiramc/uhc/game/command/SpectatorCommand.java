package fr.akiramc.uhc.game.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.profile.menu.SpectatorViewPlayersCommand;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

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

        EngineGameProfile profile = gameEngine.getProfileHandler().getProfile(sender);
        if (profile.isAlive()) {
            sender.sendMessage(CC.error("Vous devez être spectateur pour faire cette commande."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new SpectatorViewPlayersCommand(profile.isHideDeadPlayers()));
    }

    @SubCommand(names = "add", description = "Ajouter un spectateur")
    public void addSpectator(Player player, @Param(name = "target") Player target) {
        if (GameAPI.getGameHandler().getGameState() != GameState.WAITING) {
            player.sendMessage(CC.error("Vous ne pouvez pas faire cette commande alors que la partie a commencé."));
            return;
        }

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
