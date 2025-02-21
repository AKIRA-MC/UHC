package fr.akiramc.uhc.game.task;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.actionbar.ActionBarValue;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.GameProfileHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.team.Team;
import fr.akiramc.uhc.team.TeamMember;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

public class TickTask extends BukkitRunnable {
    private final GameEngine gameEngine;
    private final GameHandler gameHandler;

    private long ticks = 0;

    public TickTask(GameEngine gameEngine, GameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;

        this.runTaskTimer(gameEngine, 0, 1);
    }

    @Override
    public void run() {
        if (gameHandler.getGameState() != GameState.PLAYING) {
            return;
        }

        boolean second = ++ticks % 20 == 0;
        GameProfileHandler playerHandler = gameEngine.getProfileHandler();

        for (UUID uuid : gameEngine.getGameHandler().getPlayers()) {
            GameProfile profile = playerHandler.getProfile(uuid);
            Player player = profile == null ? null : profile.getPlayer();
            if (player == null) {
                continue;
            }

            Role role = profile.getRole();
            if (role != null) {
                role.onTick(player);

                if (second) {
                    role.onSecond(player, (int) (ticks / 20));
                    role.updatePermanentEffects(player);
                }
            }
        }
    }
}
