package fr.akiramc.uhc.profile.task;

import com.fasterxml.jackson.databind.util.ArrayIterator;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.EngineProfileHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.UUID;

public class DisconnectTask extends BukkitRunnable {
    private final GameEngine gameEngine;

    public DisconnectTask(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        this.runTaskTimer(gameEngine, 0, 20);
    }

    @Override
    public void run() {
        EngineProfileHandler playerHandler = gameEngine.getProfileHandler();
        for (UUID uuid : new ArrayList<>(gameEngine.getGameHandler().getPlayers())) {
            if (Bukkit.getPlayer(uuid) != null)
                continue;

            if (gameEngine.getProfileHandler().getProfile(uuid) != null) {
                GameProfile profile = playerHandler.getProfile(uuid);
                if (profile == null) {
                    continue;
                }

                if (profile.getOfflineRemainingTime() <= 0) {
                    profile.handleDeath(null, true);
                    continue;
                }

                profile.setOfflineRemainingTime(profile.getOfflineRemainingTime() - 1);
            }
        }
    }
}
