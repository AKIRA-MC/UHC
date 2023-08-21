package fr.rhodless.uhc.game;

import com.google.common.collect.Sets;
import fr.rhodless.bukkit.util.Cuboid;
import fr.rhodless.bukkit.util.block.BlockLocation;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.config.EngineGameConfiguration;
import fr.rhodless.uhc.game.config.GameConfiguration;
import fr.rhodless.uhc.game.cycle.EngineCycleHandler;
import fr.rhodless.uhc.game.episode.EngineEpisodeHandler;
import fr.rhodless.uhc.game.scenario.EngineScenarioHandler;
import fr.rhodless.uhc.game.start.EngineStartHandler;
import fr.rhodless.uhc.game.start.task.StartTask;
import fr.rhodless.uhc.game.state.GameState;
import fr.rhodless.uhc.game.win.EngineWinHandler;
import fr.rhodless.uhc.listeners.CancelListener;
import fr.rhodless.uhc.listeners.GameListener;
import fr.rhodless.uhc.listeners.PowerListener;
import fr.rhodless.uhc.listeners.WaitingListener;
import fr.rhodless.uhc.profile.info.GameProfile;
import io.netty.util.internal.ConcurrentSet;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.plugin.PluginManager;

import java.util.Set;
import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Setter
@Getter
public class EngineGameHandler implements GameHandler {
    private final GameEngine plugin;

    private EngineGameConfiguration gameConfiguration = new EngineGameConfiguration(this);
    private final EngineScenarioHandler scenarioHandler = new EngineScenarioHandler(this);
    private final EngineStartHandler startHandler = new EngineStartHandler(this);
    private final EngineEpisodeHandler episodeHandler = new EngineEpisodeHandler(this);
    private final EngineCycleHandler cycleHandler = new EngineCycleHandler(this);
    private final EngineWinHandler winHandler = new EngineWinHandler(this);

    private int duration = 0;
    private UUID host = null;
    private boolean chat = true;

    private final Set<UUID> whitelistSetup = Sets.newConcurrentHashSet();
    private final Set<String> whitelistedPlayers = Sets.newConcurrentHashSet();
    private final Set<UUID> coHosts = Sets.newConcurrentHashSet();
    private final Set<UUID> players = Sets.newConcurrentHashSet();
    private final Set<UUID> waitingSpectators = Sets.newConcurrentHashSet();

    private StartTask startExecutorRunnable = null;
    private GameState gameState = GameState.WAITING;

    private final World lobbyWorld;
    private final Location lobbyLocation;

    public EngineGameHandler(GameEngine plugin) {
        this.plugin = plugin;

        this.lobbyWorld = Bukkit.getWorld("world");
        this.lobbyLocation = new Location(lobbyWorld, 0.5, 230, 0.5, 180, 0);

        this.registerListeners();

        Cuboid cuboid = new Cuboid(lobbyLocation.clone().add(15, 6, 15), lobbyLocation.clone().add(-15, -1, -15));
        for (BlockLocation blockLocation : cuboid.getBlockList(true)) {
            blockLocation.getBlock().setType(Material.BARRIER);
        }
    }

    private void registerListeners() {
        PluginManager pluginManager = Bukkit.getServer().getPluginManager();

        pluginManager.registerEvents(new WaitingListener(this), plugin);
        pluginManager.registerEvents(new CancelListener(this), plugin);
        pluginManager.registerEvents(new GameListener(this), plugin);
        pluginManager.registerEvents(new PowerListener(this), plugin);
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
}
