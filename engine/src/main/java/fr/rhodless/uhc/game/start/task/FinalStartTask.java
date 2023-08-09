package fr.rhodless.uhc.game.start.task;

import fr.rhodless.bukkit.util.nms.Title;
import fr.rhodless.uhc.GameAPI;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.List;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class FinalStartTask extends BukkitRunnable {
    private int timer = 10;

    public FinalStartTask() {
        this.runTaskTimer(GameAPI.getPlugin(), 0, 20);
    }

    @Override
    public void run() {
        if (this.timer == 0) {
            GameAPI.getGameHandler().getStartHandler().startGame();
            this.cancel();
            return;
        }

        List<Integer> announce = Arrays.asList(10, 5, 4, 3, 2, 1);

        if (announce.contains(this.timer)) {
            Bukkit.getOnlinePlayers().forEach(player -> {
                Title.sendTitle(player, 10, 30, 10, "§e" + timer, "");
                player.playSound(player.getLocation(), Sound.NOTE_PLING, 1, 1);
            });
        }
        this.timer--;
    }
}
