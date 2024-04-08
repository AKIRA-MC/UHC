package fr.akiramc.uhc.world.task;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.profile.EngineProfileHandler;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.fight.ProfileFight;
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

        EngineProfileHandler engineProfileHandler = gameEngine.getProfileHandler();
        for (EngineGameProfile profile : engineProfileHandler.getProfiles()) {
            ProfileFight profileFight = profile.getFight();

            if (!profileFight.isFighting() && profileFight.getTime() != -1) {
                profileFight.endFight();
                continue;
            }

            profileFight.setTime(profileFight.getTime() - 1);
        }
    }
}
