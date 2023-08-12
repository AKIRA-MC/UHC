package fr.rhodless.uhc.updater;

import fr.rhodless.shared.API;
import fr.rhodless.shared.server.ServerData;
import fr.rhodless.shared.server.ServerType;
import fr.rhodless.shared.server.ServerUpdater;
import fr.rhodless.shared.server.bukkit.BukkitServerType;
import fr.rhodless.shared.server.bukkit.impl.uhc.UHCStatus;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.EngineGameHandler;
import fr.rhodless.uhc.game.GameHandler;
import fr.rhodless.uhc.game.config.GameConfiguration;
import fr.rhodless.uhc.game.state.GameState;
import fr.rhodless.uhc.game.timer.Timers;
import fr.rhodless.uhc.module.Module;
import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.world.WorldHandler;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;

import java.util.ArrayList;

@RequiredArgsConstructor
public class GameServerUpdater implements ServerUpdater {
    private final GameEngine gameEngine;

    @Override
    public ServerData updateServer() {
        Module module = gameEngine.getModuleHandler().getCurrentModule();
        GameHandler gameHandler = gameEngine.getGameHandler();
        GameConfiguration gameConfiguration = gameHandler.getGameConfiguration();
        WorldHandler worldHandler = gameEngine.getWorldHandler();

        GameProfile hostProfile = gameHandler.getHostProfile();
        UHCStatus uhcStatus = this.getStatus();
        GameState gameState = gameHandler.getGameState();

        return API.getServerHandler().createUHCServerData(
                getServerId(Bukkit.getPort()),
                module == null ? "..." : module.getDisplayName(),
                ServerType.BUKKIT,
                Bukkit.getPort(),
                gameHandler.getPlayers().size(),
                gameConfiguration.getSlots(),
                System.currentTimeMillis(),
                FIRST_UPDATE,
                BukkitServerType.UHC,
                gameConfiguration.getName(),
                module == null ? null : module.getGameMode(),
                uhcStatus,
                hostProfile == null ? null : hostProfile.getName(),
                hostProfile == null ? null : hostProfile.getUniqueId(),
                gameConfiguration.isSpectator(),
                gameHandler.getDuration(),
                gameState == GameState.WAITING ? gameConfiguration.getTimers().getPvPTimer() : Timers.PVP.getCustomTimer().getTimer(),
                gameState == GameState.WAITING ? gameConfiguration.getTimers().getBorderTimer() : Timers.BORDER.getCustomTimer().getTimer(),
                gameState == GameState.WAITING ? gameConfiguration.getBorder().getInitialBorder() : (int) worldHandler.getGameWorld().getWorldBorder().getSize() / 2,
                gameHandler.getGameConfiguration().isWhitelist(),
                new ArrayList<>(gameHandler.getWhitelistedPlayers())
        );
    }

    private UHCStatus getStatus() {
        EngineGameHandler gameHandler = gameEngine.getGameHandler();

        if (gameHandler.getStartExecutorRunnable() != null) {
            return UHCStatus.STARTING;
        }

        if (gameHandler.getStartHandler().isStarting()) {
            return UHCStatus.PLAYING;
        }

        return switch (gameHandler.getGameState()) {
            case WAITING -> UHCStatus.WAITING;
            case PLAYING -> UHCStatus.PLAYING;
            case FINISHED -> UHCStatus.FINISHED;
        };
    }
}
