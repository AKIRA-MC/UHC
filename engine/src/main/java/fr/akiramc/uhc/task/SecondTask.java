package fr.akiramc.uhc.task;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.GameHandler;
import org.bukkit.scheduler.BukkitRunnable;

public class SecondTask extends BukkitRunnable {
    private final GameEngine gameEngine;

    public SecondTask(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        this.runTaskTimer(gameEngine, 20L, 20L);
    }

    @Override
    public void run() {
        EngineGameHandler engineGameHandler = gameEngine.getGameHandler();
        if (engineGameHandler.getAnnounceCooldown() > 0) {
            engineGameHandler.setAnnounceCooldown(engineGameHandler.getAnnounceCooldown() - 1);
        }
    }
}
