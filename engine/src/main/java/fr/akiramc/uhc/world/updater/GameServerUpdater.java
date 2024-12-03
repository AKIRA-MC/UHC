package fr.akiramc.uhc.world.updater;

import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.impl.UHCMode;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerType;
import fr.akiramc.shared.server.ServerUpdater;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeStatus;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.blacklist.EngineBlacklistHandler;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.game.whitelist.WhitelistHandler;
import fr.akiramc.uhc.game.whitelist.WhitelistPlayer;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.world.WorldHandler;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;

import java.util.ArrayList;

public class GameServerUpdater implements ServerUpdater {
    private final GameEngine gameEngine;
    private final String modeId;

    public GameServerUpdater(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        this.modeId = API.getServerHandler().getServerOption("mode-id");

    }

    @Override
    public ServerData updateServer() {
        Module module = gameEngine.getModuleHandler().getCurrentModule();
        EngineGameHandler gameHandler = gameEngine.getGameHandler();
        GameConfiguration gameConfiguration = gameHandler.getGameConfiguration();
        WorldHandler worldHandler = gameEngine.getWorldHandler();
        EngineBlacklistHandler blacklistHandler = gameHandler.getBlacklistHandler();

        GameProfile hostProfile = gameHandler.getHostProfile();
        ModeStatus uhcStatus = this.getStatus();
        GameState gameState = gameHandler.getGameState();

        WhitelistHandler whitelistHandler = gameHandler.getWhitelistHandler();
        UHCMode mode = API.getModeHandler().getMode(modeId);

        return API.getServerHandler().createUHCServerData(
                getServerId(Bukkit.getPort()),
                module == null ? "..." : module.getDisplayName(),
                SERVER_ID,
                ServerType.BUKKIT,
                Bukkit.getPort(),
                gameHandler.getPlayers().size(),
                gameConfiguration.getSlots(),
                System.currentTimeMillis(),
                FIRST_UPDATE,
                BukkitServerType.UHC,
                gameConfiguration.getName(),
                module == null ? null : mode,
                uhcStatus,
                hostProfile == null ? null : hostProfile.getName(),
                hostProfile == null ? null : hostProfile.getUniqueId(),
                gameConfiguration.isSpectator(),
                gameHandler.getDuration(),
                gameState == GameState.WAITING ? gameConfiguration.getTimers().getPvPTimer() :
                        Timers.PVP.getCustomTimer().getTimer(),
                gameState == GameState.WAITING ? gameConfiguration.getTimers().getBorderTimer() :
                        Timers.BORDER.getCustomTimer().getTimer(),
                gameState == GameState.WAITING ? gameConfiguration.getBorder().getInitialBorder() :
                        (int) worldHandler.getGameWorld().getWorldBorder().getSize() / 2,
                whitelistHandler.isWhitelist(),
                gameHandler.isPrivateServer(),
                whitelistHandler.getWhitelistedPlayers().stream().map(WhitelistPlayer::getName).toList(),
                gameHandler.getGameConfiguration().getEnabledScenarios().stream().map(Scenario::getName).toList(),
                new ArrayList<>(gameHandler.getPlayers()),
                blacklistHandler.getBlacklist()
        );
    }

    private ModeStatus getStatus() {
        EngineGameHandler gameHandler = gameEngine.getGameHandler();

        if (gameHandler.getStartTask() != null) {
            return ModeStatus.STARTING;
        }

        if (gameHandler.getStartHandler().isStarting()) {
            return ModeStatus.PLAYING;
        }

        if (gameHandler.getWinHandler().isWon()) {
            return ModeStatus.FINISHED;
        }

        return switch (gameHandler.getGameState()) {
            case WAITING -> ModeStatus.WAITING;
            case PLAYING -> ModeStatus.PLAYING;
            case FINISHED -> ModeStatus.FINISHED;
        };
    }
}
