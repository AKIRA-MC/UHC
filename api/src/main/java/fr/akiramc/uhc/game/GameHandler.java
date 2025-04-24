package fr.akiramc.uhc.game;

import fr.akiramc.uhc.game.blacklist.BlacklistHandler;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.cycle.CycleHandler;
import fr.akiramc.uhc.game.episode.EpisodeHandler;
import fr.akiramc.uhc.game.group.GroupHandler;
import fr.akiramc.uhc.game.scenario.ScenarioHandler;
import fr.akiramc.uhc.game.start.StartHandler;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.game.whitelist.WhitelistHandler;
import fr.akiramc.uhc.module.win.WinHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.game.team.TeamHandler;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.List;
import java.util.UUID;

public interface GameHandler {
    StartHandler getStartHandler();

    EpisodeHandler getEpisodeHandler();

    CycleHandler getCycleHandler();

    ScenarioHandler getScenarioHandler();

    WinHandler getWinHandler();

    GroupHandler getGroupHandler();

    BlacklistHandler getBlacklistHandler();

    TeamHandler getTeamHandler();

    WhitelistHandler getWhitelistHandler();

    GameConfiguration getGameConfiguration();

    void setGameConfiguration(GameConfiguration gameConfiguration);

    UUID getHost();

    void setHost(UUID host);

    List<UUID> getCoHosts();

    List<UUID> getPlayers();

    List<UUID> getWaitingSpectators();

    GameState getGameState();

    void setGameState(GameState gameState);

    int getDuration();

    void setDuration(int duration);

    boolean isChat();

    void setChat(boolean chat);

    long getStartTime();

    World getLobbyWorld();

    Location getLobbyLocation();

    GameProfile getHostProfile();

    boolean isPrivateServer();
}
