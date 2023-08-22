package fr.rhodless.uhc.game.timer;

import fr.rhodless.uhc.GameAPI;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.scheduler.BukkitRunnable;

@Getter
@Setter
public abstract class CustomTimer {
    private int defaultTimer;
    private int timer;

    public CustomTimer(int timer) {
        this.defaultTimer = timer;
        this.timer = timer;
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
