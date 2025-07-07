package fr.akiramc.uhc.game.episode;

import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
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
                    gameEngine.getModuleHandler().getCurrentModule().onEpisode(episode);
                    if (episode != 2) {
                        for (Player player : Bukkit.getOnlinePlayers()) {
                            Title.sendTitle(player, 10, 20, 10, "", "§b§lÉpisode " + episode);
                            player.playSound(player.getLocation(), Sound.NOTE_PLING, 1, 1);
                            GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
                            if (profile.getRole() != null) {
                                profile.getRole().onEpisode(profile.getPlayer(), episode);
                            }
                        }
                    }
                    return;
                }

                timeBeforeNextEpisode--;
            }
        }.runTaskTimer(gameEngine, 0, 20L);
    }
}
