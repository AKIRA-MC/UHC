package fr.rhodless.uhc.task;

import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.profile.EngineGameProfileHandler;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;


public class DisconnectTask extends BukkitRunnable {
    private final GameEngine plugin;

    public DisconnectTask(GameEngine plugin) {
        this.plugin = plugin;

        this.runTaskTimer(plugin, 0, 20);
    }

    @Override
    public void run() {
        EngineGameProfileHandler corePlayerHandler = plugin.getProfileHandler();
        for (UUID uuid : plugin.getGameHandler().getPlayers()) {
            if (Bukkit.getPlayer(uuid) != null) continue;

            if (plugin.getProfileHandler().getProfile(uuid) != null) {
                GameProfile profile = corePlayerHandler.getProfile(uuid);
                if (profile == null) continue;

                if (profile.getRemainingTime() <= 0) {
                    profile.handleDeath(null, true);
                    continue;
                }

                profile.setRemainingTime(profile.getRemainingTime() - 1);
            }
        }
    }
}
