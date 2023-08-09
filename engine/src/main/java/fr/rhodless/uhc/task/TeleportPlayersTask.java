package fr.rhodless.uhc.task;

import fr.rhodless.bukkit.util.nms.Title;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.game.start.task.FinalStartTask;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class TeleportPlayersTask extends BukkitRunnable {
    private int done = 0;
    private final int initialSize = GameAPI.getGameHandler().getPlayers().size();
    private final List<UUID> remaining = new ArrayList<>(GameAPI.getGameHandler().getPlayers());

    public TeleportPlayersTask() {
        this.runTaskTimer(GameAPI.getPlugin(), 0, 2);

        Collections.shuffle(remaining);
    }

    @Override
    public void run() {
        if (this.remaining.isEmpty()) {
            new FinalStartTask();
            this.cancel();
            return;
        }

        this.done++;

        UUID uuid = this.remaining.remove(0);
        GameProfile profile = GameAPI.getProfileHandler().getProfile(uuid);

        if (profile == null || profile.getPlate() == null || profile.getPlayer() == null) {
            GameAPI.getGameHandler().getPlayers().remove(uuid);
            return;
        }
        Player player = profile.getPlayer();
        player.teleport(profile.getPlate().getCenter());

        Title.sendActionBar(CC.prefix("§fTéléportation de §a" + player.getName() + " §8(§a" + done + "§8/§a" + initialSize + "§8)"));
    }
}
