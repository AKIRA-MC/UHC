package fr.rhodless.uhc.game.task;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.GameHandler;
import fr.rhodless.uhc.game.state.GameState;
import org.bukkit.scheduler.BukkitRunnable;

public class GameTask extends BukkitRunnable {
    private final GameHandler gameHandler;

    public GameTask(GameHandler gameHandler) {
        this.gameHandler = gameHandler;
        this.runTaskTimer(GameAPI.getPlugin(), 0, 20);
    }

    @Override
    public void run() {
        if (gameHandler.getGameState() != GameState.PLAYING) return;

        gameHandler.setDuration(gameHandler.getDuration() + 1);

        GameAPI.getModuleHandler().getTimers().forEach(moduleTimer -> {
            moduleTimer.setTimer(moduleTimer.getTimer() + 1);

            if (moduleTimer.getTimer() == moduleTimer.getInitialDuration()) {
                moduleTimer.onEnable();
            }
        });
    }
}
