package fr.akiramc.uhc.game.timer.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.GamePvPEnableEvent;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.timer.CustomTimer;
import org.bukkit.Bukkit;

public class PvPTimer extends CustomTimer {
    public PvPTimer(GameEngine gameEngine, GameHandler gameHandler) {
        super(gameEngine, gameHandler, gameHandler.getGameConfiguration().getTimers().getPvPTimer());
    }

    @Override
    public void onEnable() {
        gameEngine.getWorldHandler().getGameWorld().setPVP(true);

        Bukkit.getPluginManager().callEvent(new GamePvPEnableEvent());
    }
}
