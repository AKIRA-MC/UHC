package fr.rhodless.uhc.game.start;

import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.actionbar.ActionBarTask;
import fr.rhodless.uhc.events.game.list.GameStartEvent;
import fr.rhodless.uhc.game.EngineGameHandler;
import fr.rhodless.uhc.game.config.list.ConfigurationInventories;
import fr.rhodless.uhc.game.state.GameState;
import fr.rhodless.uhc.game.task.GameTask;
import fr.rhodless.uhc.game.task.TickTask;
import fr.rhodless.uhc.game.timer.Timers;
import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.task.DisconnectTask;
import fr.rhodless.uhc.task.LoadPlayersTask;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
@Setter
public class EngineStartHandler implements StartHandler {
    private final EngineGameHandler gameHandler;
    private boolean starting;

    public EngineStartHandler(EngineGameHandler engineGameHandler) {
        this.gameHandler = engineGameHandler;
    }

    @Override
    public void startProcess() {
        GameAPI.getWorldHandler().updateBorder();

        Bukkit.getOnlinePlayers().forEach(player -> GameAPI.getProfileHandler().getProfile(player).clearInventory());
        for (UUID waitingSpectator : gameHandler.getWaitingSpectators()) {
            GameProfile profile = GameAPI.getProfileHandler().getProfile(waitingSpectator);
            if (profile.getPlayer() == null) {
                continue;
            }

            profile.setSpectator();
        }
        gameHandler.getWaitingSpectators().clear();

        new LoadPlayersTask();
        this.setStarting(true);
    }

    @Override
    public void startGame() {
        for (GameProfile profile : GameAPI.getProfileHandler().getProfiles()) {
            if (profile.getPlayer() != null) {
                if (profile.getPlate() == null) {
                    continue;
                }

                profile.getPlate().remove(profile.getPlayer());
                profile.setPlate(null);
            }
        }

        // Handles all the different start methods of the game
        Timers.handleStart();
        gameHandler.getEpisodeHandler().startEpisodeCycle();
        gameHandler.getCycleHandler().startCycleRunnable();

        GameAPI.getModuleHandler().getCurrentModule().onStart();
        gameHandler.getPlugin().getGameSidebarHandler().registerGameSidebar();

        // Call the event
        Bukkit.getPluginManager().callEvent(new GameStartEvent());

        // other stuff
        new GameTask(gameHandler);
        new TickTask(gameHandler);
        new ActionBarTask(gameHandler);

        this.setStarting(false);
        this.gameHandler.setGameState(GameState.PLAYING);

        // give the starter inventory to everyone
        for (UUID uuid : gameHandler.getPlayers()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                continue;
            }

            GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
            profile.clearInventory();
            ConfigurationInventories inventories = gameHandler.getGameConfiguration().getInventories();
            player.getInventory().setContents(inventories.getStartInventory());
            player.getInventory().setArmorContents(inventories.getStartArmor());
        }
        this.gameHandler.getScenarioHandler().handleStart();

        // start the disconnect timer (10 minutes by default)
        new DisconnectTask(gameHandler.getPlugin());

        Bukkit.broadcastMessage(CC.prefix("§fLa partie §acommence§f. Bonne chance à tous !"));
    }
}
