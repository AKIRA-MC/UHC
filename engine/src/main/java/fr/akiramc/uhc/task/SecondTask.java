package fr.akiramc.uhc.task;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.profile.EngineGameProfileHandler;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.fight.GameProfileFight;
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

        EngineGameProfileHandler engineGameProfileHandler = gameEngine.getProfileHandler();
        for (EngineGameProfile profile : engineGameProfileHandler.getProfiles()) {

            GameProfileFight gameProfileFight = profile.getFight();

            if (!gameProfileFight.isFighting() && gameProfileFight.getTime() != -1) {
                gameProfileFight.endFight();
                continue;
            }

            gameProfileFight.setTime(gameProfileFight.getTime() - 1);
        }
    }
}
