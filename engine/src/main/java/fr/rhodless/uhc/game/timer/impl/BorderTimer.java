package fr.rhodless.uhc.game.timer.impl;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.game.timer.CustomTimer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.WorldBorder;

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
public class BorderTimer extends CustomTimer {

    public BorderTimer() {
        super(GameAPI.getGameHandler().getGameConfiguration().getTimers().getBorderTimer());
    }

    @Override
    public void onEnable() {
        Bukkit.getOnlinePlayers().forEach(player -> GameAPI.getActionBarHandler().removeActionBarValue(player, "border"));
        Bukkit.broadcastMessage(CC.prefix("§fLa §ebordure §fcommence à se reduire."));
        startGameBorder();
    }

    @Override
    public void onSecond(int timeLeft) {
        if (timeLeft == 60) {
            Bukkit.broadcastMessage(" ");
            Bukkit.broadcastMessage(CC.prefix("§cRétrécissement de la §lBordure §cdans §l1 minute§c."));
            Bukkit.broadcastMessage(" ");
        }
    }

    public void startGameBorder() {
        WorldBorder worldBorder = GameAPI.getWorldHandler().getGameWorld().getWorldBorder();
        shrinkBorder(worldBorder);
    }

    private void shrinkBorder(WorldBorder worldBorder) {
        int finalSize = GameAPI.getGameHandler().getGameConfiguration().getBorder().getFinalBorder() * 2;
        double blocksSecond = GameAPI.getGameHandler().getGameConfiguration().getBorder().getBorderBlockPerSecond();
        double size = worldBorder.getSize();
        double dif = Math.abs(size - finalSize);
        double time = dif / blocksSecond;

        worldBorder.setSize(finalSize, (long) time);
    }
}
