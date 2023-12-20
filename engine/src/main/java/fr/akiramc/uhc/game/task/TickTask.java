package fr.akiramc.uhc.game.task;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.GameProfileHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

public class TickTask extends BukkitRunnable {
    private final GameHandler gameHandler;
    private int seconds = 0;

    public TickTask(GameHandler gameHandler) {
        this.gameHandler = gameHandler;
        this.runTaskTimer(GameAPI.getPlugin(), 0, 1);
    }

    @Override
    public void run() {
        if (gameHandler.getGameState() != GameState.PLAYING)
            return;

        boolean second = ++seconds % 20 == 0;
        GameProfileHandler playerHandler = GameAPI.getProfileHandler();

        for (UUID uuid : GameAPI.getGameHandler().getPlayers()) {
            GameProfile profile = playerHandler.getProfile(uuid);
            Player player = profile.getPlayer();
            if (player == null) {
                continue;
            }

            Role role = profile.getRole();
            if (role != null) {
                role.onTick(player);

                if (second) {
                    role.onSecond(player);
                    role.updatePermanentEffects(player);
                }
            }
        }
    }
}
