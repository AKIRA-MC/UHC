package fr.rhodless.uhc.game.scenario.list;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.game.scenario.ScenarioType;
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

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class CutCleanScenario extends Scenario {
    @Override
    public String getName() {
        return "CutClean";
    }

    @Override
    public ScenarioType getCategory() {
        return ScenarioType.MINING;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList("§fTous les minerais ainsi que la nourriture", "§fseront directement cuits.");
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.IRON_INGOT);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreakBlock(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        Location loc = new Location(block.getWorld(), block.getLocation().getBlockX() + 0.5D, block.getLocation().getBlockY() + 0.5D, block.getLocation().getBlockZ() + 0.5D);

        if (block.getType() == Material.IRON_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.IRON_INGOT, 3 * 2);
        }

        if (block.getType() == Material.COAL_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.COAL, 3);
        }

        if (block.getType() == Material.GOLD_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.GOLD_INGOT, 3 * 3);
        }

        if (block.getType() == Material.REDSTONE_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.REDSTONE, 3 * 3, true);
            this.drop(player, loc, Material.REDSTONE, 0, true);
            this.drop(player, loc, Material.REDSTONE, 0, true);
            this.drop(player, loc, Material.REDSTONE, 0, true);
        }

        if (block.getType() == Material.DIAMOND_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.DIAMOND, 3 * 4);
        }

        if (block.getType() == Material.QUARTZ_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.QUARTZ, 3 * 6);
        }

        if (block.getType() == Material.EMERALD_ORE) {
            block.setType(Material.AIR);
            this.drop(player, loc, Material.EMERALD, 3 * 10);
        }
    }


    @EventHandler
    public void onKill(EntityDeathEvent event) {
        if (event.getEntityType() == EntityType.PIG) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.GRILLED_PORK, 2));
            event.getDrops().add(new ItemStack(Material.LEATHER, 2));
        }

        if (event.getEntityType() == EntityType.COW) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.COOKED_BEEF, 2));
            event.getDrops().add(new ItemStack(Material.LEATHER, 2));
        }

        if (event.getEntityType() == EntityType.CHICKEN) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.COOKED_CHICKEN, 2));
            event.getDrops().add(new ItemStack(Material.FEATHER, 2));
        }

        if (event.getEntityType() == EntityType.SHEEP) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.COOKED_MUTTON, 2));
            event.getDrops().add(new ItemStack(Material.LEATHER, 2));
        }

        if (event.getEntityType() == EntityType.RABBIT) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.COOKED_RABBIT, 1));
            event.getDrops().add(new ItemStack(Material.LEATHER, 2));
        }

        if (event.getEntityType() == EntityType.SPIDER) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.SPIDER_EYE, 1));
            event.getDrops().add(new ItemStack(Material.STRING, 2));
        }

        if (event.getEntityType() == EntityType.SKELETON) {
            event.getDrops().clear();
            event.getDrops().add(new ItemStack(Material.BONE, 2));
            event.getDrops().add(new ItemStack(Material.ARROW, 3));
        }
    }

    private void drop(Player player, Location location, Material material, int experience) {
        this.drop(player, location, material, experience, false);
    }

    private void drop(Player player, Location location, Material material, int experience, boolean forceDrop) {
        boolean isToInventory = GameAPI.getGameHandler().getScenarioHandler().getEnabledScenarios()
                .stream().anyMatch(scenario -> scenario instanceof IntoInventoryScenario);

        ItemStack toAdd = new ItemStack(material, 1);
        if (isToInventory) {
            if (canAdd(player, toAdd) && !forceDrop) {
                player.getInventory().addItem(toAdd);
            } else {
                location.getWorld().dropItemNaturally(location, toAdd);
            }
        } else {
            location.getWorld().dropItemNaturally(location, toAdd);
        }

        experience *= (GameAPI.getGameHandler().getGameConfiguration().getRates().getExperienceRate() / 100F);
        if (experience > 0) {
            if (isToInventory && !forceDrop) {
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

    private void drop(Player player, Location location, Material material) {
        this.drop(player, location, material, 0);
    }
}
