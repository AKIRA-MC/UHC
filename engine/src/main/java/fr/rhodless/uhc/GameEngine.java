package fr.rhodless.uhc;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.command.EngineCommandHandler;
import fr.rhodless.shared.API;
import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.protocol.ProtocolHandler;
import fr.rhodless.shared.server.ServerHandler;
import fr.rhodless.shared.server.protocol.queue.QueueCreatePacket;
import fr.rhodless.uhc.actionbar.EngineActionBarHandler;
import fr.rhodless.uhc.command.*;
import fr.rhodless.uhc.command.admin.WorldCommand;
import fr.rhodless.uhc.game.EngineGameHandler;
import fr.rhodless.uhc.help.EngineHelpHandler;
import fr.rhodless.uhc.item.EngineItemHandler;
import fr.rhodless.uhc.listeners.GlobalListener;
import fr.rhodless.uhc.listeners.ItemListener;
import fr.rhodless.uhc.module.EngineModuleHandler;
import fr.rhodless.uhc.module.Module;
import fr.rhodless.uhc.npc.EngineAttackNPCHandler;
import fr.rhodless.uhc.overrider.GameSubCommandOverrider;
import fr.rhodless.uhc.profile.EngineGameProfileHandler;
import fr.rhodless.uhc.saves.EngineSavedConfigurationHandler;
import fr.rhodless.uhc.saves.SavedConfiguration;
import fr.rhodless.uhc.saves.protocol.listener.SavedCreateListener;
import fr.rhodless.uhc.saves.protocol.listener.SavedDeleteListener;
import fr.rhodless.uhc.saves.protocol.listener.SavedUpdateListener;
import fr.rhodless.uhc.saves.protocol.packet.SavedCreatePacket;
import fr.rhodless.uhc.saves.protocol.packet.SavedDeletePacket;
import fr.rhodless.uhc.saves.protocol.packet.SavedUpdatePacket;
import fr.rhodless.uhc.sidebar.GameSidebarHandler;
import fr.rhodless.uhc.task.PlayersCheckTask;
import fr.rhodless.uhc.updater.GameServerUpdater;
import fr.rhodless.uhc.world.EngineWorldHandler;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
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

    private GameSidebarHandler gameSidebarHandler;

    @Override
    public void onEnable() {
        GameAPI.setImplementation(instance = this);

        this.registerHandlers();
        this.registerCommands();
        this.registerProtocol();

        new PlayersCheckTask(this);

        this.getServer().getPluginManager().registerEvents(new GlobalListener(this), this);
        this.getServer().getPluginManager().registerEvents(new ItemListener(this), this);

        API.getServerHandler().setServerUpdater(new GameServerUpdater(this));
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

        this.gameSidebarHandler = new GameSidebarHandler(this);
    }

    private void registerCommands() {
        EngineCommandHandler commandHandler = BukkitEngine.getInstance().getCommandHandler();

        commandHandler.registerCommandWithSubCommands(new HostCommand(this));
        commandHandler.registerCommandWithSubCommands(new WorldCommand(this));
        commandHandler.registerCommandWithSubCommands(new WhitelistCommand(this));
        commandHandler.registerCommandWithSubCommands(new SpectatorCommand(this));
        commandHandler.registerCommandWithSubCommands(new GroupCommand(this));

        commandHandler.registerCommands(new PlayerCommand(this));
        commandHandler.registerCommands(new HostCommand(this));
        commandHandler.registerCommands(new DuelCommand(this));
        commandHandler.registerCommands(new HelpCommand(this));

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
                this.getLogger().severe("Il semblerait qu'aucun module n'est chargé. Veuillez vérifier que le module se charge après le plugin UHC.");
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
