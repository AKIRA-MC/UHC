package fr.rhodless.uhc.game.timer.impl;

import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.events.game.list.GamePvPEnableEvent;
import fr.rhodless.uhc.game.timer.CustomTimer;
import org.bukkit.Bukkit;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class PvPTimer extends CustomTimer {
    public PvPTimer() {
        super(GameAPI.getGameHandler().getGameConfiguration().getTimers().getPvPTimer());
    }

    @Override
    public void onEnable() {
        Bukkit.broadcastMessage(CC.prefix("§fLe §cPvP §fest désormais §aactivé§f."));
        GameAPI.getWorldHandler().getGameWorld().setPVP(true);

        Bukkit.getPluginManager().callEvent(new GamePvPEnableEvent());
    }
}
