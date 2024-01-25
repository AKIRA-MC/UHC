package fr.akiramc.uhc.game.timer;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.scheduler.BukkitRunnable;

@Getter
@Setter
public abstract class CustomTimer {
    protected final GameEngine gameEngine;
    protected final GameHandler gameHandler;

    private int defaultTimer;
    private int timer;

    public CustomTimer(GameEngine gameEngine, GameHandler gameHandler, int timer) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;

        this.timer = timer;
        this.defaultTimer = timer;
    }

    public void onStart() {
        new BukkitRunnable() {
            @Override
            public void run() {
                timer--;
                onSecond(timer);

                if (timer <= 0) {
                    cancel();
                    onEnable();
                }
            }
        }.runTaskTimer(GameAPI.getPlugin(), 0, 20);
    }

    public abstract void onEnable();

    public void onSecond(int timeLeft) {

    }
}
