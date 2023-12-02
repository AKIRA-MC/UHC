package fr.akiramc.uhc.game;

import com.google.common.collect.Sets;
import fr.akiramc.bukkit.protocol.HostAnnouncePacket;
import fr.akiramc.shared.API;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.blacklist.EngineBlacklistHandler;
import fr.akiramc.uhc.game.config.EngineGameConfiguration;
import fr.akiramc.uhc.game.config.GameConfiguration;
import fr.akiramc.uhc.game.cycle.EngineCycleHandler;
import fr.akiramc.uhc.game.episode.EngineEpisodeHandler;
import fr.akiramc.uhc.game.group.EngineGroupHandler;
import fr.akiramc.uhc.game.scenario.EngineScenarioHandler;
import fr.akiramc.uhc.game.start.EngineStartHandler;
import fr.akiramc.uhc.game.start.task.StartTask;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.game.win.EngineWinHandler;
import fr.akiramc.uhc.listeners.CancelListener;
import fr.akiramc.uhc.listeners.GameListener;
import fr.akiramc.uhc.listeners.PowerListener;
import fr.akiramc.uhc.listeners.WaitingListener;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.PluginManager;

import java.util.Set;
import java.util.UUID;

@Setter
@Getter
public class EngineGameHandler implements GameHandler {
    private final GameEngine gameEngine;

    private final EngineScenarioHandler scenarioHandler = new EngineScenarioHandler(this);
    private final EngineStartHandler startHandler = new EngineStartHandler(this);
    private final EngineEpisodeHandler episodeHandler = new EngineEpisodeHandler(this);
    private final EngineCycleHandler cycleHandler = new EngineCycleHandler(this);
    private final EngineWinHandler winHandler = new EngineWinHandler(this);
    private final EngineGroupHandler groupHandler = new EngineGroupHandler(this);
    private final EngineBlacklistHandler blacklistHandler = new EngineBlacklistHandler(this);

    private EngineGameConfiguration gameConfiguration = new EngineGameConfiguration(this);

    private final Set<UUID> whitelistSetup = Sets.newConcurrentHashSet();
    private final Set<String> whitelistedPlayers = Sets.newConcurrentHashSet();

    private final Set<UUID> coHosts = Sets.newConcurrentHashSet();
    private final Set<UUID> players = Sets.newConcurrentHashSet();
    private final Set<UUID> waitingSpectators = Sets.newConcurrentHashSet();

    private final World lobbyWorld;
    private final Location lobbyLocation;


    private int duration = 0;
    private UUID host = null;
    private boolean chat = true;

    private StartTask startExecutorRunnable = null;
    private GameState gameState = GameState.WAITING;

    private int announceCooldown = 0;

    private long startTime = -1L;

    public EngineGameHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        this.lobbyWorld = Bukkit.getWorld("world");
        this.lobbyLocation = new Location(lobbyWorld, 0.5, 180, 0.5, 90, 0);

        this.registerListeners();
    }

    private void registerListeners() {
        PluginManager pluginManager = Bukkit.getServer().getPluginManager();

        pluginManager.registerEvents(new WaitingListener(this), gameEngine);
        pluginManager.registerEvents(new CancelListener(this), gameEngine);
        pluginManager.registerEvents(new GameListener(this), gameEngine);
        pluginManager.registerEvents(new PowerListener(this), gameEngine);
    }

    public Location getLobbyLocation() {
        return lobbyLocation.clone().add(0, 1, 0);
    }

    @Override
    public void setGameConfiguration(GameConfiguration gameConfiguration) {
        this.gameConfiguration = (EngineGameConfiguration) gameConfiguration;
    }

    @Override
    public boolean isWhitelisted(String target) {
        for (String s : GameAPI.getGameHandler().getWhitelistedPlayers()) {
            if (s.equalsIgnoreCase(target)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public GameProfile getHostProfile() {
        if (this.host == null) {
            return null;
        }

        return GameAPI.getProfileHandler().getProfile(this.host);
    }

    public void announceHost() {
        String serverId = API.getServerHandler().getServerId(Bukkit.getPort());
        this.announceCooldown = 120;
        API.getProtocolHandler().sendPacket(new HostAnnouncePacket(serverId));
    }


}
