package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.utils.Random;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.PacketPlayOutWorldEvent;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimberScenario extends WrappedScenario {
    private static final int MAX_TIMER = 90;

    private final Map<Location, Integer> limitTimber = new HashMap<>();

    public TimberScenario(GameEngine gameEngine) {
        super(gameEngine);
    }

    @Override
    public String getName() {
        return "Timber";
    }

    @Override
    public ScenarioType getCategory() {
        return ScenarioType.MINING;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7Lorsque vous minerez un bloc",
                "§7appartenant à un §ctronc d'arbre§7,",
                "§7l'arbre entier tombera."
        );
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return false;
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.GOLD_AXE);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled() && !event.getPlayer().getGameMode().equals(GameMode.SURVIVAL))
            return;

        if (!Timers.PVP.isLoading())
            return;
        if (!(event.getBlock().getType().name().contains("LOG")))
            return;

        limitTimber.put(event.getBlock().getLocation(), 0);
        breakBlock(event.getBlock(), event.getBlock().getLocation(), event.getPlayer());
    }

    public void breakBlock(Block b, Location model, Player player) {
        JavaPlugin main = gameEngine;

        if (limitTimber.containsKey(model)) {
            if (limitTimber.get(model) >= MAX_TIMER) {
                limitTimber.remove(model);
                return;

            } else limitTimber.put(model, limitTimber.get(model) + 1);
        } else {
            return;
        }

        PacketPlayOutWorldEvent packet = new PacketPlayOutWorldEvent(2001, new BlockPosition(b.getX(), b.getY(), b.getZ()),
                b.getTypeId(), false);
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
        b.breakNaturally();

        if (percentChance(5))
            b.getWorld().dropItem(b.getLocation(), new ItemStack(Material.APPLE, 1));

        new BukkitRunnable() {
            public void run() {
                Block above = blockNext(b, 0, 1, 0);
                if (isWoodOrLeaves(above)) {
                    breakBlock(above, model, player);
                }
            }
        }.runTaskLater(main, 1);

        new BukkitRunnable() {
            public void run() {
                Block behind = blockNext(b, 1, 0, 0);
                if (isWoodOrLeaves(behind)) {
                    breakBlock(behind, model, player);
                }
            }
        }.runTaskLater(main, 2);

        new BukkitRunnable() {
            public void run() {
                Block ahead = blockNext(b, -1, 0, 0);
                if (isWoodOrLeaves(ahead)) {
                    breakBlock(ahead, model, player);
                }
            }
        }.runTaskLater(main, 3);

        new BukkitRunnable() {
            public void run() {
                Block left = blockNext(b, 0, 0, 1);
                if (isWoodOrLeaves(left)) {
                    breakBlock(left, model, player);
                }
            }
        }.runTaskLater(main, 4);

        new BukkitRunnable() {
            public void run() {
                Block right = blockNext(b, 0, 0, -1);
                if (isWoodOrLeaves(right)) {
                    breakBlock(right, model, player);
                }
            }
        }.runTaskLater(main, 5);

        new BukkitRunnable() {
            public void run() {
                Block below = blockNext(b, 0, -1, 0);
                if (isWoodOrLeaves(below)) {
                    breakBlock(below, model, player);
                }
            }
        }.runTaskLater(main, 6);
    }

    public boolean isWoodOrLeaves(Block b) {
        Material m = b.getType();
        return m.name().contains("LOG");
    }

    public Block blockNext(Block b, int x, int y, int z) {
        Location loc = b.getLocation();
        Location above = new Location(b.getWorld(), loc.getBlockX() + x, loc.getBlockY() + y, loc.getBlockZ() + z);
        return above.getBlock();
    }

    private int getRandom() {
        return Random.RANDOM.nextInt(100) + 1;
    }

    public boolean percentChance(int zeroAcent) {
        return getRandom() <= zeroAcent;
    }
}
