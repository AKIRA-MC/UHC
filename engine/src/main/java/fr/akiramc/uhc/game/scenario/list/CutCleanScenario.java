package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class CutCleanScenario extends WrappedScenario {
    public CutCleanScenario(GameEngine gameEngine) {
        super(gameEngine);
    }

    @Override
    public String getName() {
        return "CutClean";
    }

    @Override
    public ScenarioType getCategory() {
        return EngineScenarioType.MINING;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7Tous les minerais ainsi",
                "§7que la nourriture seront",
                "§7directement cuits"
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.IRON_INGOT);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreakBlock(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        Location loc = new Location(block.getWorld(), block.getLocation().getBlockX() + 0.5D, block.getLocation().getBlockY() + 0.5D,
                block.getLocation().getBlockZ() + 0.5D);
        boolean classic = gameEngine.getModuleHandler().getCurrentModule().isClassicLayout();

        if (block.getType() == Material.IRON_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.IRON_INGOT, classic ? 1 : 5);
        }

        if (block.getType() == Material.COAL_ORE) {
            block.setType(Material.AIR);
            if (!classic || Math.random() >= 0.4) {
                this.drop(player, loc, Material.COAL, classic ? 1 : 2);
            }
        }

        if (block.getType() == Material.GOLD_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.GOLD_INGOT, classic ? 2 : 9);
        }

        if (block.getType() == Material.REDSTONE_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.REDSTONE, classic ? 1 : 4, true);
            this.drop(player, loc, Material.REDSTONE, classic ? 1 : 3, true);
            this.drop(player, loc, Material.REDSTONE, classic ? 1 : 3, true);
            this.drop(player, loc, Material.REDSTONE, classic ? 0 : 3, true);
        }

        if (block.getType() == Material.DIAMOND_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.DIAMOND, classic ? 3 : 13);
        }

        if (block.getType() == Material.QUARTZ_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.QUARTZ, classic ? 4 : 12);
        }

        if (block.getType() == Material.EMERALD_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.EMERALD, classic ? 7 : 15);
        }
    }

    @EventHandler
    public void onKill(EntityDeathEvent event) {
        if (event.getEntityType() == EntityType.PIG) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.GRILLED_PORK, 1));
            event.getDrops().add(new ItemStack(Material.LEATHER, 1));
        }

        if (event.getEntityType() == EntityType.COW) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.COOKED_BEEF, 1));
            event.getDrops().add(new ItemStack(Material.LEATHER, 1));
        }

        if (event.getEntityType() == EntityType.CHICKEN) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.COOKED_CHICKEN, 1));
            event.getDrops().add(new ItemStack(Material.FEATHER, 1));
        }

        if (event.getEntityType() == EntityType.SHEEP) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.COOKED_MUTTON, 1));
            event.getDrops().add(new ItemStack(Material.LEATHER, 1));
        }

        if (event.getEntityType() == EntityType.RABBIT) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.COOKED_RABBIT, 1));
            event.getDrops().add(new ItemStack(Material.LEATHER, 1));
        }

        if (event.getEntityType() == EntityType.SPIDER) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.SPIDER_EYE, 1));
            event.getDrops().add(new ItemStack(Material.STRING, 1));
        }

        if (event.getEntityType() == EntityType.SKELETON) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.BONE, 1));
            event.getDrops().add(new ItemStack(Material.ARROW, 1));
        }
    }

    private void drop(Player player, Location location, Material material, int experience) {
        this.drop(player, location, material, experience, false);
    }

    private void drop(Player player, Location location, Material material, int experience, boolean forceDrop) {

        ItemStack toAdd = new ItemStack(material, 1);
        if (canAdd(player, toAdd) && !forceDrop) {
            player.getInventory().addItem(toAdd);
        } else {
            location.getWorld().dropItemNaturally(location, toAdd);
        }

        experience *= (int) (gameEngine.getGameHandler().getGameConfiguration().getRates().getExperienceRate() / 100F);
        if (experience > 0) {
            if (!forceDrop) {
                player.giveExp(experience);
            } else {
                location.getWorld().spawn(location, ExperienceOrb.class).setExperience(experience);
            }
        }
    }

    public boolean canAdd(Player player, ItemStack is) {
        int foundcount = is.getAmount();
        for (ItemStack stack : player.getInventory().getContents()) {
            if (stack == null) {
                foundcount -= is.getMaxStackSize();
                continue;
            }
            if (stack.getType() == is.getType()) {
                if (stack.getDurability() == is.getDurability()) {
                    foundcount -= is.getMaxStackSize() - stack.getAmount();
                }
            }
        }
        return foundcount <= 0;
    }
}
