package fr.akiramc.uhc.game;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.EventManager;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.protocol.HostAnnouncePacket;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.role.LootBoxRole;
import fr.akiramc.shared.server.protocol.queue.CreateQueuePacket;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.blacklist.EngineBlacklistHandler;
import fr.akiramc.uhc.game.command.HostCommand;
import fr.akiramc.uhc.game.command.SpectatorCommand;
import fr.akiramc.uhc.game.command.StaffCommand;
import fr.akiramc.uhc.game.command.WhitelistCommand;
import fr.akiramc.uhc.game.configuration.EngineGameConfiguration;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.cycle.EngineCycleHandler;
import fr.akiramc.uhc.game.episode.EngineEpisodeHandler;
import fr.akiramc.uhc.game.group.EngineGroupHandler;
import fr.akiramc.uhc.game.listener.FakeItemListener;
import fr.akiramc.uhc.game.listener.GameListener;
import fr.akiramc.uhc.game.listener.MatchListener;
import fr.akiramc.uhc.game.listener.WaitingListener;
import fr.akiramc.uhc.game.scenario.EngineScenarioHandler;
import fr.akiramc.uhc.game.start.EngineStartHandler;
import fr.akiramc.uhc.game.start.task.StartTask;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.game.whitelist.EngineWhitelistHandler;
import fr.akiramc.uhc.game.win.EngineWinHandler;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.profile.EngineProfileHandler;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.game.team.EngineTeamHandler;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.PluginManager;

import java.util.*;

@Setter
@Getter
public class EngineGameHandler implements GameHandler {
    private final GameEngine gameEngine;

    private final EngineScenarioHandler scenarioHandler;
    private final EngineStartHandler startHandler;
    private final EngineEpisodeHandler episodeHandler;
    private final EngineCycleHandler cycleHandler;
    private final EngineWinHandler winHandler;
    private final EngineGroupHandler groupHandler;
    private final EngineBlacklistHandler blacklistHandler;
    private final EngineTeamHandler teamHandler;
    private final EngineWhitelistHandler whitelistHandler;

    private final List<UUID> coHosts = new ArrayList<>();
    private final List<UUID> players = new ArrayList<>();
    private final List<UUID> playingPlayers = new ArrayList<>();
    private final List<UUID> spectators = new ArrayList<>();
    private final List<UUID> waitingSpectators = new ArrayList<>();

    private final World lobbyWorld;
    private final Location lobbyLocation;

    private EngineGameConfiguration gameConfiguration;

    private GameState gameState = GameState.WAITING;

    private int duration = 0;

    private UUID host;
    private int announceCooldown = 0;

    private boolean chat = true;

    private StartTask startTask = null;
    private long startTime = -1L;

    private boolean privateServer;
    private boolean cancelledShutdown = false;

    private int totalPlayers = 0;

    public EngineGameHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        this.scenarioHandler = new EngineScenarioHandler(gameEngine, this);
        this.startHandler = new EngineStartHandler(gameEngine, this);
        this.episodeHandler = new EngineEpisodeHandler(gameEngine, this);
        this.cycleHandler = new EngineCycleHandler(gameEngine, this);
        this.winHandler = new EngineWinHandler(gameEngine, this);
        this.groupHandler = new EngineGroupHandler(gameEngine, this);
        this.blacklistHandler = new EngineBlacklistHandler(gameEngine, this);
        this.gameConfiguration = new EngineGameConfiguration(gameEngine, this);
        this.teamHandler = new EngineTeamHandler(gameEngine, this);
        this.whitelistHandler = new EngineWhitelistHandler(gameEngine);

        this.lobbyWorld = Bukkit.getWorld("world");
        this.lobbyLocation = new Location(lobbyWorld, 0.5, 190, 0.5, 90, 0);

        this.privateServer = System.getProperty("fr.akiramc.shared.private-server", "false").equalsIgnoreCase("true");
        this.host = API.getServerHandler().getCreator();

        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new MatchListener(gameEngine), gameEngine);
        pluginManager.registerEvents(new GameListener(gameEngine, this), gameEngine);
        pluginManager.registerEvents(new WaitingListener(gameEngine, this), gameEngine);

        EventManager eventManager = PacketEvents.getAPI().getEventManager();
        eventManager.registerListener(new FakeItemListener(gameEngine));

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        HostCommand hostCommand = new HostCommand(gameEngine);

        commandHandler.registerCommandWithSubCommands(hostCommand);
        commandHandler.registerCommands(hostCommand);

        commandHandler.registerCommandWithSubCommands(new WhitelistCommand(gameEngine));
        commandHandler.registerCommandWithSubCommands(new SpectatorCommand(gameEngine));
        commandHandler.registerCommands(new StaffCommand(gameEngine));
    }

    public Location getLobbyLocation() {
        return lobbyLocation.clone().add(0, 1, 0);
    }

    @Override
    public void setGameConfiguration(GameConfiguration gameConfiguration) {
        this.gameConfiguration = (EngineGameConfiguration) gameConfiguration;

        API.getProfileHandler().loadProfile(this.host,profile -> gameConfiguration.getEnabledRoles().removeIf(enabledRole -> {
            LootBoxRole role = Arrays.stream(LootBoxRole.values()).filter(lootBoxRole -> lootBoxRole.getName().equals(enabledRole.getName())).findFirst().orElse(null);
            if (profile.getRanks().hasPermission(17)) {
                return false;
            }
            return role != null && !role.isDefaultUnlocked() && !profile.getUnlockedRoles().contains(enabledRole.getName());
        }));

    }

    @Override
    public GameProfile getHostProfile() {
        if (this.host == null) {
            return null;
        }

        return gameEngine.getProfileHandler().getProfile(this.host);
    }

    public void announceHost() {
        String serverId = API.getServerHandler().getServerId(Bukkit.getIp(), Bukkit.getPort());
        this.announceCooldown = 120;
        API.getProtocolHandler().sendPacket(new HostAnnouncePacket(serverId));
    }

    public void loadGame(UUID hostId) {
        String hostName = API.getProfileHandler().getUsername(hostId);
        gameEngine.getWorldHandler().loadHologram(hostName);
        Module module = gameEngine.getModuleHandler().getCurrentModule();

        EngineProfileHandler profileHandler = gameEngine.getProfileHandler();
        if (!profileHandler.getProfilesMap().containsKey(hostId)) {
            profileHandler.getProfilesMap().put(hostId, new EngineGameProfile(gameEngine, module, hostName, hostId));
        }

        ClientAPI.getInstance().getProtocolHandler().sendPacket(new CreateQueuePacket(module.getModeId(),
                API.getServerHandler().getServerId(Bukkit.getIp(), Bukkit.getPort())));
    }
}
