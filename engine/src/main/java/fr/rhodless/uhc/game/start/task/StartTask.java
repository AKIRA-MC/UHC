package fr.rhodless.uhc.game.start.task;

import fr.rhodless.bukkit.util.nms.Title;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.EngineGameHandler;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class StartTask extends BukkitRunnable {
    private int timer = 10;
    private final Map<Integer, String> titles = new HashMap<>();

    public StartTask() {
        this.runTaskTimer(GameAPI.getPlugin(), 0, 20);

        titles.put(10, "§a10");
        titles.put(5, "§a➎");
        titles.put(4, "§a➍");
        titles.put(3, "§e➌");
        titles.put(2, "§6➋");
        titles.put(1, "§c➊");
    }

    @Override
    public void run() {
        if (timer <= 0) {
            EngineGameHandler gameHandler = GameEngine.getInstance().getGameHandler();

            gameHandler.getStartHandler().startProcess();
            gameHandler.setStartExecutorRunnable(null);
            cancel();
        }

        if (titles.containsKey(timer)) {
            Bukkit.getOnlinePlayers().forEach(player -> {
                Title.sendTitle(player, 0, 30, 0, titles.get(timer), "");
                player.playSound(player.getLocation(), Sound.NOTE_PLING, 1, 1);
            });
        }

        timer--;
    }
}
