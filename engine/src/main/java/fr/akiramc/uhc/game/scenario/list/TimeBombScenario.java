package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.scenario.configuration.list.bool.BooleanConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.list.timer.TimerConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.DirectionalContainer;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class TimeBombScenario extends WrappedScenario {
    private final Map<Location, TimeBombData> activeBombs = new HashMap<>();

    public TimeBombScenario(GameEngine gameEngine) {
        super(gameEngine,
                new ChestExplodesConfiguration(true),
                new ExplosionTimerConfiguration(30)
        );
    }

    @Override
    public String getName() {
        return "TimeBomb";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7À la mort d'un joueur, un §ccoffre",
                "§7apparaît contenant son loot et",
                "§cexplose §7après un certain temps."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.TNT);
    }

    @Override
    public ScenarioType getCategory() {
        return EngineScenarioType.COMBAT;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    public void handleDeath(List<ItemStack> contents, List<ItemStack> armorContents, Location deathLocation) {
        List<ItemStack> allItems = new ArrayList<>();
        allItems.addAll(contents);
        allItems.addAll(armorContents);

        createTimeBomb(deathLocation, allItems);
    }

    private void createTimeBomb(Location location, List<ItemStack> allItems) {
        if (location.getY() <= 0 || location.getY() > 255) {
            dropItemsNaturally(location, allItems);
            return;
        }

        Location chestLocation = location.getBlock().getLocation();
        BlockFace facing = getPlayerFacing(location.getYaw());

        Block chestBlock1 = chestLocation.getBlock();
        chestBlock1.setType(Material.CHEST);
        chestBlock1.setMetadata("TIME_BOMB", new FixedMetadataValue(gameEngine, true));

        Chest chest1 = (Chest) chestBlock1.getState();
        DirectionalContainer chestData1 = (DirectionalContainer) chest1.getData();
        chestData1.setFacingDirection(facing);
        chest1.setData(chestData1);
        chest1.update();

        Location chestLocation2 = getAdjacentLocation(chestLocation, facing);
        Block chestBlock2 = chestLocation2.getBlock();
        chestBlock2.setType(Material.CHEST);
        chestBlock1.setMetadata("TIME_BOMB", new FixedMetadataValue(gameEngine, true));

        Chest chest2 = (Chest) chestBlock2.getState();
        DirectionalContainer chestData2 = (DirectionalContainer) chest2.getData();
        chestData2.setFacingDirection(facing);
        chest2.setData(chestData2);
        chest2.update();

        Inventory chestInventory = chest1.getInventory();

        for (ItemStack item : allItems) {
            if (item == null) {
                continue;
            }

            if (chestInventory.firstEmpty() != -1) {
                chestInventory.addItem(item);
            } else {
                chestLocation.getWorld().dropItemNaturally(chestLocation, item);
            }
        }

        boolean chestExplodes = getConfiguration(ChestExplodesConfiguration.class).getValue();

        if (chestExplodes) {
            int explosionTime = getConfiguration(ExplosionTimerConfiguration.class).getValue();

            TimeBombData bombData = new TimeBombData(chestLocation, explosionTime);
            activeBombs.put(chestLocation, bombData);

            startBombTimer(bombData);
        } else {
            Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
                chest1.setType(Material.AIR);
                chest2.setType(Material.AIR);
            }, 2 * 20 * 60);
        }
    }

    private BlockFace getPlayerFacing(float yaw) {
        yaw = yaw % 360;
        if (yaw < 0) yaw += 360;

        if (yaw >= 315 || yaw < 45) {
            return BlockFace.SOUTH;
        } else if (yaw >= 45 && yaw < 135) {
            return BlockFace.WEST;
        } else if (yaw >= 135 && yaw < 225) {
            return BlockFace.NORTH;
        } else {
            return BlockFace.EAST;
        }
    }

    private Location getAdjacentLocation(Location baseLocation, BlockFace facing) {
        return switch (facing) {
            case NORTH, SOUTH -> baseLocation.clone().add(1, 0, 0);
            case EAST, WEST -> baseLocation.clone().add(0, 0, 1);
            default -> baseLocation.clone().add(1, 0, 0);
        };
    }

    private void dropItemsNaturally(Location location, List<ItemStack> items) {
        for (ItemStack item : items) {
            location.getWorld().dropItemNaturally(location, item);
        }
    }

    private void startBombTimer(TimeBombData bombData) {
        BukkitTask task = new BukkitRunnable() {
            int timeLeft = bombData.getExplosionTime();

            @Override
            public void run() {
                if (timeLeft <= 0) {
                    explodeBomb(bombData);
                    cancel();
                    return;
                }

                timeLeft--;
            }
        }.runTaskTimer(gameEngine, 0L, 20L);

        bombData.setTask(task);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() == Material.CHEST && block.hasMetadata("TIME_BOMB")) {
            Chest chest = (Chest) block.getState();
            if (chest.getInventory().getContents().length != 0) {
                event.setCancelled(true);
            }
        }
    }

    private void explodeBomb(TimeBombData bombData) {
        Location location = bombData.getLocation();

        activeBombs.remove(location);

        location.getWorld().createExplosion(location.getX(), location.getY(), location.getZ(), 2.0f, false, false);
    }

    @Getter
    @Setter
    private static class ChestExplodesConfiguration extends BooleanConfiguration {
        public ChestExplodesConfiguration(boolean defaultValue) {
            super("Coffre explose", defaultValue);
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.TNT);
        }

        @Override
        public List<String> getDescription() {
            return Arrays.asList(
                    "§7Si activé, le coffre explosera",
                    "§7après un certain temps.",
                    "§7Sinon, le coffre restera",
                    "§7permanent sur la map."
            );
        }
    }

    @Getter
    @Setter
    private static class ExplosionTimerConfiguration extends TimerConfiguration {
        public ExplosionTimerConfiguration(int defaultValue) {
            super("Temps d'explosion", defaultValue);
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.WATCH);
        }

        @Override
        public List<String> getDescription() {
            return Arrays.asList(
                    "§7Le temps avant que la bombe",
                    "§cexplose §7après la mort d'un joueur.",
                    "§7§oNe s'applique que si l'explosion",
                    "§7§oest activée."
            );
        }

        @Override
        public int minValue() {
            return 10;
        }

        @Override
        public int maxValue() {
            return 120;
        }

        @Override
        public TimerConfigurationType getType() {
            return TimerConfigurationType.NORMAL;
        }
    }

    @Getter
    @Setter
    private static class TimeBombData {
        private final Location location;
        private final int explosionTime;
        private BukkitTask task;

        public TimeBombData(Location location, int explosionTime) {
            this.location = location;
            this.explosionTime = explosionTime;
        }
    }
}