package fr.rhodless.uhc.task;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.state.GameState;
import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.GameEngine;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class PlayersCheckTask extends BukkitRunnable {
    private final GameEngine plugin;

    public PlayersCheckTask(GameEngine plugin) {
        this.plugin = plugin;

        this.runTaskTimer(GameAPI.getPlugin(), 0, 10);
    }

    @Override
    public void run() {
        if (plugin.getGameHandler().getGameState() == GameState.WAITING) {
            for (Player player1 : Bukkit.getOnlinePlayers()) {
                if (player1.getLocation().getBlockY() < 0) {
                    player1.teleport(GameAPI.getGameHandler().getLobbyLocation());
                }
            }

            for (UUID uuid : plugin.getGameHandler().getPlayers()) {
                if (Bukkit.getPlayer(uuid) == null) continue;
                Player player = Bukkit.getPlayer(uuid);
                GameProfile info = GameAPI.getProfileHandler().getProfile(player);

                if (info.getPlate() == null) continue;
                if (player.getLocation().getBlockY() < info.getPlate().getCenter().getBlockY() - 5) {
                    player.teleport(info.getPlate().getCenter());
                }
            }
        }

        if (plugin.getGameHandler().getGameState() == GameState.PLAYING) {
            Bukkit.getOnlinePlayers().forEach(player -> {
                World world = GameAPI.getWorldHandler().getGameWorld();
                WorldBorder border = world.getWorldBorder();
                if (plugin.getGameHandler().getPlayers().contains(player.getUniqueId())) return;

                if (player.getWorld().equals(world) && (player.getLocation().getX() > border.getSize() / 2
                        || player.getLocation().getX() < -border.getSize() / 2
                        || player.getLocation().getZ() > border.getSize() / 2
                        || player.getLocation().getZ() < -border.getSize() / 2
                        || player.getLocation().getY() < 0)) {
                    player.teleport(world.getSpawnLocation());
                }
            });
        }
    }
}
