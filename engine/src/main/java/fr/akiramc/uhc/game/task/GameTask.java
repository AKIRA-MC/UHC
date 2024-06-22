package fr.akiramc.uhc.game.task;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.GameSecondEvent;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.group.GroupHandler;
import fr.akiramc.uhc.game.group.GroupParameter;
import fr.akiramc.uhc.game.state.GameState;
import org.bukkit.scheduler.BukkitRunnable;

public class GameTask extends BukkitRunnable {
    private final GameEngine gameEngine;
    private final GameHandler gameHandler;

    public GameTask(GameEngine gameEngine, GameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;

        this.runTaskTimer(gameEngine, 0, 20);
    }

    @Override
    public void run() {
        if (gameHandler.getGameState() != GameState.PLAYING) {
            return;
        }

        gameHandler.setDuration(gameHandler.getDuration() + 1);
        GameSecondEvent event = new GameSecondEvent(gameHandler.getDuration());
        gameEngine.getServer().getPluginManager().callEvent(event);

        gameEngine.getModuleHandler().getTimers().forEach(moduleTimer -> {
            moduleTimer.setTimer(moduleTimer.getTimer() + 1);

            if (moduleTimer.getTimer() == moduleTimer.getInitialDuration()) {
                moduleTimer.onEnable();
            }
        });

        GroupHandler groupHandler = gameHandler.getGroupHandler();
        if (!groupHandler.isAutomaticGroup()) {
            return;
        }

        for (GroupParameter groupParameter : groupHandler.getGroupParameters()) {
            if (groupParameter.getGroup() >= groupHandler.getGroupSize()) {
                continue;
            }

            if (groupParameter.getPredicate().test(null)) {
                groupHandler.setGroupSize(groupParameter.getGroup());
                groupHandler.alertGroup();
                break;
            }
        }
    }
}
