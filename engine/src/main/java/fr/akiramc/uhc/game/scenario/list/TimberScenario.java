package fr.akiramc.uhc.game.scenario.list;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEffect;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.utils.Random;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.PacketEncoder;
import net.minecraft.server.v1_8_R3.PacketPlayOutWorldEvent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimberScenario extends WrappedScenario {
    private static final int MAX_TIMER = 200;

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
        return EngineScenarioType.MINING;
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
        return true;
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.GOLD_AXE);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!(event.getBlock().getType().name().contains("LOG"))) {
            return;
        }

        limitTimber.put(event.getBlock().getLocation(), 0);
        breakBlock(event.getBlock(), event.getBlock().getLocation(), event.getPlayer());
    }

    public void breakBlock(Block block, Location model, Player player) {
        if (limitTimber.containsKey(model)) {
            if (limitTimber.get(model) >= MAX_TIMER) {
                limitTimber.remove(model);
                return;
            } else {
                limitTimber.put(model, limitTimber.get(model) + 1);
            }
        } else {
            return;
        }

        Vector3i vector3i = new Vector3i(block.getX(), block.getY(), block.getZ());
        int combinedId = block.getTypeId() + (block.getData() << 12);
        WrapperPlayServerEffect effect = new WrapperPlayServerEffect(2001, vector3i, combinedId, false);
        PacketEvents.getAPI().getPlayerManager().sendPacket(player, effect);
        block.breakNaturally();

        for (BlockFace blockFace : new BlockFace[] {BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST, BlockFace.UP, BlockFace.DOWN}) {
            Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
                Block relative = block.getRelative(blockFace);
                if (relative.getType() == Material.LOG || (relative.getType() == Material.LOG_2 && relative.getData() != 1)) {
                    breakBlock(relative, model, player);
                }
            }, 1);
        }
    }
}
