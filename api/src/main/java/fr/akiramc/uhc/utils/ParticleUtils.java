package fr.akiramc.uhc.utils;

import fr.akiramc.bukkit.util.particle.ParticleEffect;
import fr.akiramc.uhc.GameAPI;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

import static fr.akiramc.uhc.utils.Random.RANDOM;

public class ParticleUtils {
    public static List<Location> getSphereParticleLocations(Location loc, float radius, int divide) {
        List<Location> toReturn = new ArrayList<>();

        double inc = (2 * Math.PI) / (radius * divide);
        for (double angle = 0; angle < 2 * Math.PI; angle += inc) {
            double x = radius * Math.cos(angle);
            double z = radius * Math.sin(angle);

            toReturn.add(loc.clone().add(x, 0, z));
        }

        return toReturn;
    }

    public static List<Location> getSphereParticleLocations(Location loc, float radius) {
        return getSphereParticleLocations(loc, radius, 15);
    }

    public static void sendParticlesAroundPlayer(Player player, Effect effect, int ticks) {
        new BukkitRunnable() {
            int timer = ticks;

            @Override
            public void run() {
                if (timer-- <= 0) {
                    cancel();
                    return;
                }

                if (!GameAPI.getProfileHandler().getProfile(player).isAlive()) {
                    return;
                }

                double x = RANDOM.nextDouble() * (RANDOM.nextBoolean() ? 1 : -1);
                double z = RANDOM.nextDouble() * (RANDOM.nextBoolean() ? 1 : -1);
                double y = RANDOM.nextDouble() * (RANDOM.nextBoolean() ? 1 : -1);

                player.spigot().playEffect(player.getLocation().add(x, y + 1.5, z), effect, 0, 0, 0, 0, 0, 0, 1, 1);
            }
        }.runTaskTimer(GameAPI.getPlugin(), 0, 1);
    }

    public static void sendParticlesAroundPlayer(Player player, ParticleEffect effect, ParticleEffect.OrdinaryColor color, int ticks) {
        new BukkitRunnable() {
            int timer = ticks;

            @Override
            public void run() {
                if (timer-- <= 0) {
                    cancel();
                    return;
                }

                if (!GameAPI.getProfileHandler().getProfile(player).isAlive()) {
                    return;
                }

                double x = RANDOM.nextDouble() * (RANDOM.nextBoolean() ? 1 : -1);
                double z = RANDOM.nextDouble() * (RANDOM.nextBoolean() ? 1 : -1);
                double y = RANDOM.nextDouble() * (RANDOM.nextBoolean() ? 1 : -1);
                effect.display(color, player.getLocation().add(x, y + 1.5, z));
            }
        }.runTaskTimer(GameAPI.getPlugin(), 0, 1);
    }
}