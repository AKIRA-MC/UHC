package fr.rhodless.uhc.game.episode;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.game.EngineGameHandler;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

@Getter
@Setter
@RequiredArgsConstructor
public class EngineEpisodeHandler implements EpisodeHandler {
    private final EngineGameHandler gameHandler;

    private int episode = 1;
    private int timeBeforeNextEpisode = 20 * 60;

    @Override
    public void startEpisodeCycle() {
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
