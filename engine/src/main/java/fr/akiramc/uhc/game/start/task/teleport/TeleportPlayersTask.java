package fr.akiramc.uhc.game.start.task.teleport;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.uhc.GameEngine;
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

    private final int initialSize;
    private final List<UUID> remaining;
    private int done = 0;

    public TeleportPlayersTask(GameEngine gameEngine) {
        this.runTaskTimer(gameEngine, 0, 2);

        this.gameEngine = gameEngine;
        this.initialSize = gameEngine.getGameHandler().getPlayers().size();
        this.remaining = new ArrayList<>(gameEngine.getGameHandler().getPlayers());

        Collections.shuffle(remaining);
    }

    @Override
    public void run() {
        if (this.remaining.isEmpty()) {
            gameEngine.getWorldHandler().removeLobby();

            new FinalStartTask(gameEngine);
            this.cancel();
            return;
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
        player.sendMessage(CC.prefix("§fVous avez été téléporté avec §asuccès§f."));

        Title.sendActionBar(CC.prefix("§fTéléportation de §a" + player.getName() + " §8(§a" + done + "§8/§a" + initialSize + "§8)"));
    }
}
