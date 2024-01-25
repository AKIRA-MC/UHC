package fr.akiramc.uhc.game.timer.impl;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.actionbar.ActionBarValue;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.timer.CustomTimer;
import fr.akiramc.uhc.game.timer.Timers;
import org.bukkit.Bukkit;

public class InvincibilityTimer extends CustomTimer {
    public InvincibilityTimer(GameEngine gameEngine, GameHandler gameHandler) {
        super(gameEngine, gameHandler, 30);
    }

    @Override
    public void onEnable() {
        Bukkit.getOnlinePlayers().forEach(player -> gameEngine.getActionBarHandler().removeActionBarValue(player, "invincibility"));
        Bukkit.broadcastMessage(CC.prefix("§fVous pouvez maintenant §eprendre §fdes §cdégâts§f."));
    }

    @Override
    public void onSecond(int timeLeft) {
        Bukkit.getOnlinePlayers().forEach(player -> {
            int defaultTimer = Timers.INVINCIBILITY.getCustomTimer().getDefaultTimer();

            String timer = TimeUtil.compactedDuration(this.getTimer() * 1000L);
            gameEngine.getActionBarHandler().addActionBarValue(player, new ActionBarValue("invincibility",
                    "Invincibilité", "§a§l" + timer));
        });
    }
}
