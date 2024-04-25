package fr.akiramc.uhc.game.start.task;

import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;

public class StartTask extends BukkitRunnable {
    private final GameEngine gameEngine;

    private final Map<Integer, String> titles = new HashMap<>();
    private int timer = !ClientAPI.DEV ? 2 : 10;

    public StartTask(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        this.runTaskTimer(gameEngine, 0, 20);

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
            EngineGameHandler gameHandler = gameEngine.getGameHandler();

            gameHandler.getStartHandler().startProcess();
            gameHandler.setStartTask(null);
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
