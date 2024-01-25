package fr.akiramc.uhc.game.episode;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

@Getter
@Setter
public class EngineEpisodeHandler implements EpisodeHandler {
    private final GameEngine gameEngine;
    private final EngineGameHandler gameHandler;

    private int episode = 1;
    private int timeBeforeNextEpisode = 20 * 60;

    public EngineEpisodeHandler(GameEngine gameEngine, EngineGameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;
    }

    @Override
    public void startEpisodeTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (timeBeforeNextEpisode == 0) {
                    timeBeforeNextEpisode = 20 * 60;

                    episode++;
                    GameAPI.getModuleHandler().getCurrentModule().onEpisode(episode);
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
                        if (profile.getRole() != null) {
                            profile.getRole().onEpisode(profile.getPlayer(), episode);
                        }
                    }
                    return;
                }

                timeBeforeNextEpisode--;
            }
        }.runTaskTimer(GameAPI.getPlugin(), 0, 20L);
    }
}
