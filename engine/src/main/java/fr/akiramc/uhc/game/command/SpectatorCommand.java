package fr.akiramc.uhc.game.command;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
@MainCommand(displayName = "Spectateur", names = "spec", helpCommand = "help", description = "Commandes de spectateurs")
public class SpectatorCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = "add", description = "Ajouter un spectateur")
    public void addSpectator(Player player, @Param(name = "target") Player target) {
        if (gameEngine.getGameHandler().getGameState() != GameState.WAITING) {
            player.sendMessage(CC.prefix("§cTu ne peux pas ajouter de spectateurs en jeu.", CC.UHC_PREFIX));
            return;
        }

        if (!gameEngine.getProfileHandler().getProfile(player).hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être l'hôte pour utiliser cette commande.", CC.UHC_PREFIX));
            return;
        }

        if (gameEngine.getGameHandler().getWaitingSpectators().contains(target.getUniqueId())) {
            player.sendMessage(CC.prefix("§cCe joueur est déjà un spectateur.", CC.UHC_PREFIX));
            return;
        }

        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
        EngineGameHandler gameHandler = gameEngine.getGameHandler();

        gameHandler.getWaitingSpectators().add(target.getUniqueId());
        gameHandler.getPlayers().remove(target.getUniqueId());
        targetProfile.clearInventory();

        target.setGameMode(GameMode.SPECTATOR);

        player.sendMessage(CC.prefix("§fLe joueur §e" + target.getName() + " §fa été §aajouté§f en tant que §bspectateur§f.", CC.UHC_PREFIX));
    }

    @SubCommand(names = "remove", description = "Retirer un spectateur")
    public void removeSpectator(Player player, @Param(name = "target") Player target) {
        if (!gameEngine.getProfileHandler().getProfile(player).hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être l'hôte pour utiliser cette commande.", CC.UHC_PREFIX));
            return;
        }

        if (gameEngine.getGameHandler().getGameState() != GameState.WAITING) {
            player.sendMessage(CC.prefix("§cTu ne peux pas enlever de spectateurs en jeu.", CC.UHC_PREFIX));
            return;
        }


        Profile profile = API.getProfileHandler().getProfile(target.getUniqueId());
        if (!gameEngine.getGameHandler().getWaitingSpectators().contains(target.getUniqueId()) || (profile != null && profile.getStaff().isStaff())) {
            player.sendMessage(CC.prefix("§cCe joueur n'est pas un spectateur.", CC.UHC_PREFIX));
            return;
        }

        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
        EngineGameHandler gameHandler = gameEngine.getGameHandler();

        gameHandler.getWaitingSpectators().remove(target.getUniqueId());
        gameHandler.getPlayers().add(target.getUniqueId());
        targetProfile.refreshHotbar();
        target.teleport(gameEngine.getGameHandler().getLobbyLocation());

        player.sendMessage(CC.prefix("§fLe joueur §e" + target.getName() + " §fa été §cretiré§f des §bspectateurs§f.", CC.UHC_PREFIX));
    }
}
