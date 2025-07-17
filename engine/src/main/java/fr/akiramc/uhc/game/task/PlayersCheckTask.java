package fr.akiramc.uhc.game.task;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

public class PlayersCheckTask extends BukkitRunnable {
    private final GameEngine gameEngine;

    public PlayersCheckTask(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        this.runTaskTimer(gameEngine, 0, 10);
    }

    @Override
    public void run() {
        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            for (Player otherPlayer : Bukkit.getOnlinePlayers()) {
                if (otherPlayer.getGameMode() != GameMode.SPECTATOR && otherPlayer.getLocation().getBlockY() < 140) {
                    otherPlayer.teleport(gameEngine.getGameHandler().getLobbyLocation());
                }
            }

            for (UUID uuid : gameEngine.getGameHandler().getPlayers()) {
                if (Bukkit.getPlayer(uuid) == null)
                    continue;
                Player player = Bukkit.getPlayer(uuid);
                GameProfile info = gameEngine.getProfileHandler().getProfile(player);

                if (info.getPlate() == null)
                    continue;
                if (player.getLocation().getBlockY() < info.getPlate().getCenter().getBlockY() - 5) {
                    player.teleport(info.getPlate().getCenter());
                }
            }
        }

        if (gameEngine.getGameHandler().getGameState() == GameState.PLAYING) {
            Bukkit.getOnlinePlayers().forEach(player -> {
                World world = gameEngine.getWorldHandler().getGameWorld();
                WorldBorder border = world.getWorldBorder();
                boolean alive = gameEngine.getGameHandler().getPlayers().contains(player.getUniqueId());

                if (player.getWorld().equals(world) && (player.getLocation().getX() > border.getSize() / 2
                        || player.getLocation().getX() < -border.getSize() / 2
                        || player.getLocation().getZ() > border.getSize() / 2
                        || player.getLocation().getZ() < -border.getSize() / 2
                        || player.getLocation().getY() < 0)) {
                    if (alive) {
                        Location playerLoc = player.getLocation();
                        double borderRadius = border.getSize() / 2;

                        double clampedX = Math.max(-borderRadius, Math.min(borderRadius, playerLoc.getX()));
                        double clampedZ = Math.max(-borderRadius, Math.min(borderRadius, playerLoc.getZ()));

                        if (Math.abs(playerLoc.getX()) > borderRadius) {
                            clampedX = playerLoc.getX() > 0 ? borderRadius : -borderRadius;
                        }
                        if (Math.abs(playerLoc.getZ()) > borderRadius) {
                            clampedZ = playerLoc.getZ() > 0 ? borderRadius : -borderRadius;
                        }

                        int highestY = world.getHighestBlockYAt((int) clampedX, (int) clampedZ);
                        int safeY = Math.max(1, Math.min(highestY + 1, world.getMaxHeight() - 2));

                        Location teleportLocation = new Location(world, clampedX, safeY, clampedZ);
                        teleportLocation.setYaw(playerLoc.getYaw());
                        teleportLocation.setPitch(playerLoc.getPitch());

                        player.teleport(teleportLocation);
                    } else {
                        player.teleport(world.getSpawnLocation());
                    }
                }
            });
        }
    }
}
