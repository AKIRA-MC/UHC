package fr.rhodless.uhc.task;

import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.nms.Title;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.profile.info.plate.EngineGameProfileTeleportPlate;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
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
public class LoadPlayersTask extends BukkitRunnable {
    private int done = 0;
    private final int initialSize = GameAPI.getGameHandler().getPlayers().size();
    private final List<UUID> remaining = new ArrayList<>(GameAPI.getGameHandler().getPlayers());

    public LoadPlayersTask() {
        this.runTaskTimer(GameAPI.getPlugin(), 0, 2);
    }

    @Override
    public void run() {
        if (this.remaining.isEmpty()) {
            Bukkit.getScheduler().runTaskLater(GameAPI.getPlugin(), TeleportPlayersTask::new, 40);
            this.cancel();
            return;
        }

        this.done++;

        UUID uuid = this.remaining.remove(0);
        GameProfile profile = GameAPI.getProfileHandler().getProfile(uuid);
        if (profile == null) return;

        int radius = GameAPI.getGameHandler().getGameConfiguration().getBorder().getInitialBorder() - 75;
        double n = 6.283185307179586 - 6.283185307179586 / initialSize * this.done;
        double x = radius * Math.cos(n);
        double z = radius * Math.sin(n);
        Location location = new Location(GameAPI.getWorldHandler().getGameWorld(), x, 200, z);

        EngineGameProfileTeleportPlate plate = new EngineGameProfileTeleportPlate(location);
        profile.setPlate(plate);
        plate.create();

        Title.sendActionBar(CC.prefix("§aCréations§f des points de spawn §8(§a" + this.done + "§8/§a" + this.initialSize + "§8)"));

    }
}
