package fr.akiramc.uhc.game.start.task.teleport;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.game.start.task.FinalStartTask;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class TeleportPlayersTask extends BukkitRunnable {
    private final GameEngine gameEngine;

    private final boolean instantStart;
    private final int initialSize;
    private final List<UUID> remaining;

    private int done = 0;

    public TeleportPlayersTask(GameEngine gameEngine, boolean instantStart) {
        this.runTaskTimer(gameEngine, 0, 4);

        this.gameEngine = gameEngine;
        this.instantStart = instantStart;
        this.initialSize = gameEngine.getGameHandler().getPlayers().size();
        this.remaining = new ArrayList<>(gameEngine.getGameHandler().getPlayers());

        Collections.shuffle(remaining);
    }

    @Override
    public void run() {
        if (this.remaining.isEmpty()) {
            gameEngine.getWorldHandler().removeLobby();

            if (instantStart) {
                gameEngine.getGameHandler().getStartHandler().startGame();
            } else {
                new FinalStartTask(gameEngine);
            }
            this.cancel();
            return;
        }

        for (Scenario enabledScenario : gameEngine.getGameHandler().getScenarioHandler().getEnabledScenarios()) {
            enabledScenario.onPreStart();
        }

        this.done++;

        UUID uuid = this.remaining.remove(0);
        GameProfile profile = gameEngine.getProfileHandler().getProfile(uuid);

        if (profile == null || profile.getPlate() == null || profile.getPlayer() == null) {
            gameEngine.getGameHandler().getPlayers().remove(uuid);
            return;
        }

        Player player = profile.getPlayer();
        player.teleport(profile.getPlate().getCenter());

        Title.sendActionBar("§8» §6§lTéléportations §fen cours §7(§e" + done + "§7/§e" + initialSize + "§7) §8«");
    }
}
