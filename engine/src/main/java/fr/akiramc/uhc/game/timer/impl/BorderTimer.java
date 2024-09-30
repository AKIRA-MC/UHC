package fr.akiramc.uhc.game.timer.impl;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.configuration.list.ConfigurationBorder;
import fr.akiramc.uhc.game.timer.CustomTimer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.WorldBorder;

@Getter
@Setter
public class BorderTimer extends CustomTimer {
    public BorderTimer(GameEngine gameEngine, GameHandler gameHandler) {
        super(gameEngine, gameHandler, gameHandler.getGameConfiguration().getTimers().getBorderTimer());
    }

    @Override
    public void onEnable() {
        Bukkit.getOnlinePlayers().forEach(player -> gameEngine.getActionBarHandler().removeActionBarValue(player, "border"));
        Bukkit.broadcastMessage(CC.prefix("§fLa §6bordure §fcommence à se reduire.", CC.UHC_PREFIX));
        startGameBorder();
    }

    @Override
    public void onSecond(int timeLeft) {
        if (timeLeft == 60) {
            Bukkit.broadcastMessage(" ");
            Bukkit.broadcastMessage(CC.prefix("§cRétrécissement de la §lBordure §cdans §l1 minute§c.", CC.UHC_PREFIX));
            Bukkit.broadcastMessage(" ");
        }
    }

    public void startGameBorder() {
        WorldBorder worldBorder = gameEngine.getWorldHandler().getGameWorld().getWorldBorder();
        shrinkBorder(worldBorder);
    }

    private void shrinkBorder(WorldBorder worldBorder) {
        ConfigurationBorder border = gameHandler.getGameConfiguration().getBorder();
        int finalSize = border.getFinalBorder() * 2;
        double blocksSecond = border.getBorderBlockPerSecond();
        double size = worldBorder.getSize();
        double dif = Math.abs(size - finalSize);
        double time = dif / blocksSecond;

        worldBorder.setSize(finalSize, (long) time);
    }
}
