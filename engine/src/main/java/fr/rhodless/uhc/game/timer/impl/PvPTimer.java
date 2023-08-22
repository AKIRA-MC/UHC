package fr.rhodless.uhc.game.timer.impl;

import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.events.game.list.GamePvPEnableEvent;
import fr.rhodless.uhc.game.timer.CustomTimer;
import org.bukkit.Bukkit;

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
