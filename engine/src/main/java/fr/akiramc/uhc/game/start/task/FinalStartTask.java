package fr.akiramc.uhc.game.start.task;

import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.uhc.GameEngine;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.List;

public class FinalStartTask extends BukkitRunnable {
    private final GameEngine gameEngine;

    private int timer = !ClientAPI.DEV ? 2 : 10;

    public FinalStartTask(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        this.runTaskTimer(gameEngine, 0, 20);
    }

    @Override
    public void run() {
        if (this.timer == 0) {
            gameEngine.getGameHandler().getStartHandler().startGame();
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
