package fr.rhodless.uhc.game.timer.impl;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.actionbar.ActionBarValue;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.utils.GlobalUtils;
import fr.rhodless.shared.util.TimeUtil;
import fr.rhodless.uhc.game.timer.CustomTimer;
import fr.rhodless.uhc.game.timer.Timers;
import org.bukkit.Bukkit;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class InvincibilityTimer extends CustomTimer {

    public InvincibilityTimer() {
        super(30);
    }

    @Override
    public void onEnable() {
        Bukkit.getOnlinePlayers().forEach(player -> GameAPI.getActionBarHandler().removeActionBarValue(player, "invincibility"));
        Bukkit.broadcastMessage(CC.prefix("§fVous pouvez maintenant §eprendre §fdes §cdégâts§f."));
    }

    @Override
    public void onSecond(int timeLeft) {
        Bukkit.getOnlinePlayers().forEach(player -> {
            int defaultTimer = Timers.INVINCIBILITY.getCustomTimer().getDefaultTimer();

            String progressBar = GlobalUtils.getProgressBar(defaultTimer - this.getTimer(), defaultTimer, 15);
            String timer = TimeUtil.getReallyNiceTime2(this.getTimer() * 1000L);

            GameAPI.getActionBarHandler().addActionBarValue(player, new ActionBarValue("invincibility", "Invincibilité §8(§eTimer§8)", "§8[" + progressBar + "§8] §f" + timer));
        });
    }
}
