package fr.akiramc.uhc.world;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.utils.Random;
import fr.akiramc.uhc.util.world.OrePopulator;
import fr.akiramc.uhc.utils.GlobalUtils;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.text.DecimalFormat;

@Getter
@Setter
public class WorldGeneration {
    private final GameEngine gameEngine;

    private final World world;
    private final OrePopulator orePopulator = new OrePopulator();

    private final int radius;
    private final double totalChunkToLoad;
    public boolean finished;
    private double percentage;
    private double currentChunkLoad;
    private int cx;
    private int cz;

    public WorldGeneration(GameEngine gameEngine, World world, int r) {
        this.gameEngine = gameEngine;

        this.finished = false;
        this.percentage = 0.0D;
        this.totalChunkToLoad = Math.pow(r, 2.0D) / 64.0D;
        this.currentChunkLoad = 0.0D;
        this.cx = -r;
        this.cz = -r;
        this.world = world;
        this.radius = r;

        orePopulator.addRule(new OrePopulator.Rule(Material.DIAMOND_ORE, 1, 0, 16, 1));
        orePopulator.addRule(new OrePopulator.Rule(Material.GOLD_ORE, 1, 5, 30, 2));
        orePopulator.addRule(new OrePopulator.Rule(Material.REDSTONE_ORE, 1, 0, 16, 8));
        orePopulator.addRule(new OrePopulator.Rule(Material.LAPIS_ORE, 1, 0, 32, 7));
        orePopulator.addRule(new OrePopulator.Rule(Material.IRON_ORE, 1, 0, 64, 6));
        orePopulator.addRule(new OrePopulator.Rule(Material.COAL_ORE, 1, 0, 128, 17));
    }

    public void load() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (int i = 0; i < 30 && !finished; i++) {
                    Location loc = new Location(world, cx, 0.0D, cz);

                    if (!loc.getChunk().isLoaded()) {
                        loc.getWorld().loadChunk(loc.getChunk().getX(), loc.getChunk().getZ(), true);
                    }
                    orePopulator.populate(world, Random.RANDOM, loc.getChunk());

                    cx = cx + 16;
                    currentChunkLoad = currentChunkLoad + 1.0D;
                    if (cx > radius) {
                        cx = -radius;
                        cz = cz + 16;
                        if (cz > radius) {
                            currentChunkLoad = totalChunkToLoad;
                            finished = true;
                        }
                    }
                }
                percentage = currentChunkLoad / totalChunkToLoad * 100.0D;
                if (finished) {
                    Bukkit.broadcastMessage(CC.prefix("§fLa génération de la map est §aterminée§f."));
                    cancel();
                }
            }
        }.runTaskTimer(gameEngine, 0, 1);
        sendMessage();
    }

    private void sendMessage() {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (isFinished()) {
                    cancel();
                }

                for (Player player : Bukkit.getOnlinePlayers()) {
                    double percentage = Math.min(getPercentage(), 100D);
                    DecimalFormat decimalFormat = new DecimalFormat("##.#");

                    Title.sendActionBar(player, CC.prefix("§eGénération §8» §8[§r" + GlobalUtils.getProgressBar((int) percentage, 100, 20) +
                            "§8] §a" + decimalFormat.format(percentage) + "%"));
                }
            }
        }.runTaskTimer(gameEngine, 0, 1);
    }
}