package fr.akiramc.uhc;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.EngineCommandHandler;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.server.ServerHandler;
import fr.akiramc.uhc.actionbar.EngineActionBarHandler;
import fr.akiramc.uhc.command.*;
import fr.akiramc.uhc.command.admin.WorldCommand;
import fr.akiramc.uhc.command.staff.StaffCommand;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.help.EngineHelpHandler;
import fr.akiramc.uhc.item.EngineItemHandler;
import fr.akiramc.uhc.listeners.GlobalListener;
import fr.akiramc.uhc.listeners.ItemListener;
import fr.akiramc.uhc.listeners.LogListener;
import fr.akiramc.uhc.log.EngineLogHandler;
import fr.akiramc.uhc.module.EngineModuleHandler;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.nametag.BundledWaitingAdapter;
import fr.akiramc.uhc.nametag.EngineEffectNameTagHandler;
import fr.akiramc.uhc.npc.EngineAttackNPCHandler;
import fr.akiramc.uhc.overrider.GameSubCommandOverrider;
import fr.akiramc.uhc.poll.EnginePollHandler;
import fr.akiramc.uhc.profile.EngineGameProfileHandler;
import fr.akiramc.uhc.saves.EngineSavedConfigurationHandler;
import fr.akiramc.uhc.saves.mongo.adapters.RoleTypeAdapter;
import fr.akiramc.uhc.saves.mongo.adapters.ScenarioTypeAdapter;
import fr.akiramc.uhc.saves.protocol.listener.SavedCreateListener;
import fr.akiramc.uhc.saves.protocol.listener.SavedDeleteListener;
import fr.akiramc.uhc.saves.protocol.listener.SavedUpdateListener;
import fr.akiramc.uhc.saves.protocol.packet.SavedCreatePacket;
import fr.akiramc.uhc.saves.protocol.packet.SavedDeletePacket;
import fr.akiramc.uhc.saves.protocol.packet.SavedUpdatePacket;
import fr.akiramc.uhc.sidebar.GameSidebarHandler;
import fr.akiramc.uhc.task.PlayersCheckTask;
import fr.akiramc.uhc.task.SecondTask;
import fr.akiramc.uhc.updater.GameServerUpdater;
import fr.akiramc.uhc.world.EngineWorldHandler;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class GameEngine extends JavaPlugin implements GameAPI.Implementation {
    @Getter
    private static GameEngine instance;

    private EngineGameHandler gameHandler;
    private EngineGameProfileHandler profileHandler;
    private EngineWorldHandler worldHandler;
    private EngineModuleHandler moduleHandler;
    private EngineSavedConfigurationHandler savedConfigurationHandler;
    private EngineActionBarHandler actionBarHandler;
    private EngineItemHandler itemHandler;
    private EngineHelpHandler helpHandler;
    private EngineAttackNPCHandler attackNPCHandler;
    private EngineEffectNameTagHandler effectNameTagHandler;
    private EngineLogHandler logHandler;
    private EnginePollHandler pollHandler;

    private GameSidebarHandler gameSidebarHandler;

    @Override
    public void onEnable() {
        // game api implementation
        GameAPI.setImplementation(instance = this);

        // registers
        this.registerHandlers();
        this.registerCommands();
        this.registerProtocol();

        // game global task
        new PlayersCheckTask(this);
        new SecondTask(this);

        // listeners
        this.getServer().getPluginManager().registerEvents(new GlobalListener(this), this);
        this.getServer().getPluginManager().registerEvents(new ItemListener(this), this);
        this.getServer().getPluginManager().registerEvents(new LogListener(this), this);

        // paste the lobby
        Bukkit.getScheduler().runTaskLater(this, () -> this.worldHandler.pasteLobby(), 5);

        // nametag adapter
        BukkitAPI.getNametagHandler().registerAdapter(new BundledWaitingAdapter());

        // gson type adapters
        API.getProtocolHandler().registerTypeAdapter(Scenario.class, new ScenarioTypeAdapter());
        API.getProtocolHandler().registerTypeAdapter(QuickRoleInfo.class, new RoleTypeAdapter());

        // server updater
        Bukkit.getScheduler().runTaskLater(this, () -> API.getServerHandler().setServerUpdater(new GameServerUpdater(this)), 5 * 20);
    }

    @Override
    public void onDisable() {
        ServerHandler serverHandler = API.getServerHandler();

        serverHandler.removeServer(Bukkit.getPort());
        serverHandler.setStopped(true);
    }

    private void registerHandlers() {
        this.gameHandler = new EngineGameHandler(this);
        this.profileHandler = new EngineGameProfileHandler(this);
        this.worldHandler = new EngineWorldHandler(this);
        this.moduleHandler = new EngineModuleHandler(this);
        this.savedConfigurationHandler = new EngineSavedConfigurationHandler(this);
        this.actionBarHandler = new EngineActionBarHandler(this);
        this.itemHandler = new EngineItemHandler(this);
        this.helpHandler = new EngineHelpHandler(this);
        this.attackNPCHandler = new EngineAttackNPCHandler(this);
        this.effectNameTagHandler = new EngineEffectNameTagHandler(this);
        this.logHandler = new EngineLogHandler(this);
        this.pollHandler = new EnginePollHandler(this);

        this.gameSidebarHandler = new GameSidebarHandler(this);
    }

    private void registerCommands() {
        EngineCommandHandler commandHandler = BukkitEngine.getInstance().getCommandHandler();

        commandHandler.registerCommandWithSubCommands(new HostCommand(this));
        commandHandler.registerCommandWithSubCommands(new WorldCommand(this));
        commandHandler.registerCommandWithSubCommands(new WhitelistCommand(this));
        commandHandler.registerCommandWithSubCommands(new SpectatorCommand(this));
        commandHandler.registerCommandWithSubCommands(new GroupCommand(this));
        commandHandler.registerCommandWithSubCommands(new BlacklistCommand(this));
        commandHandler.registerCommandWithSubCommands(new PollCommand(this));

        commandHandler.registerCommands(new PlayerCommand(this));
        commandHandler.registerCommands(new HostCommand(this));
        commandHandler.registerCommands(new DuelCommand(this));
        commandHandler.registerCommands(new AskHelpCommand(this));
        commandHandler.registerCommands(new StaffCommand(this));

        commandHandler.registerSubCommandOverrider(new GameSubCommandOverrider(this));
        this.getServer().getScheduler().runTaskLater(this, () -> {
            try {
                Module module = this.moduleHandler.getCurrentModule();

                String commandPrefix = module.getCommandPrefix();
                commandHandler.getNonFixedCommands().put("module", commandPrefix);

                if (moduleHandler.getOtherCommands() != null) {
                    commandHandler.getNonFixedObjects().put("module", moduleHandler.getOtherCommands());

                    commandHandler.registerCommands(moduleHandler.getOtherCommands());
                }

                ModuleCommand moduleCommand = new ModuleCommand(this);
                commandHandler.registerCommandWithSubCommands(moduleCommand);
                commandHandler.registerCommands(moduleCommand);
            } catch (NullPointerException e) {
                e.printStackTrace();
                this.getLogger().severe("Il semblerait qu'aucun module n'est chargé. Veuillez vérifier que le module " +
                        "se charge après le plugin UHC.");
                this.getServer().shutdown();
            }
        }, 5L);
    }

    private void registerProtocol() {
        ProtocolHandler protocolHandler = ClientAPI.getInstance().getProtocolHandler();
        protocolHandler.registerAdapter(SavedUpdatePacket.class, new SavedUpdateListener());
        protocolHandler.registerAdapter(SavedCreatePacket.class, new SavedCreateListener());
        protocolHandler.registerAdapter(SavedDeletePacket.class, new SavedDeleteListener());
    }

    @Override
    public JavaPlugin getPlugin() {
        return this;
    }
}
