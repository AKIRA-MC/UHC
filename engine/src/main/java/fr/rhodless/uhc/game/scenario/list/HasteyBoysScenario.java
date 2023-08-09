package fr.rhodless.uhc.game.scenario.list;

import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.game.scenario.ScenarioType;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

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
public class HasteyBoysScenario extends Scenario {
    @Override
    public String getName() {
        return "HasteyBoys";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§fTous les outils que vous craftez seront",
                "§fEfficiency 3 et Unbreaking 3."
        );
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.DIAMOND_HOE);
    }

    @Override
    public ScenarioType getCategory() {
        return ScenarioType.MINING;
    }

    @EventHandler
    public void onPrepareItemCraft(PrepareItemCraftEvent event) {
        Material itemType = event.getInventory().getResult().getType();
        switch (itemType) {
            case WOOD_PICKAXE:
            case WOOD_AXE:
            case WOOD_SPADE:
            case WOOD_HOE:
            case STONE_PICKAXE:
            case STONE_AXE:
            case STONE_SPADE:
            case STONE_HOE:
            case IRON_PICKAXE:
            case IRON_AXE:
            case IRON_SPADE:
            case IRON_HOE:
            case GOLD_PICKAXE:
            case GOLD_AXE:
            case GOLD_SPADE:
            case GOLD_HOE:
            case DIAMOND_PICKAXE:
            case DIAMOND_AXE:
            case DIAMOND_SPADE:
            case DIAMOND_HOE:
                ItemStack item = event.getRecipe().getResult();
                ItemMeta itemMeta = item.getItemMeta();
                itemMeta.addEnchant(Enchantment.DIG_SPEED, 3, true);
                itemMeta.addEnchant(Enchantment.DURABILITY, 3, true);
                item.setItemMeta(itemMeta);
                event.getInventory().setResult(item);
        }
    }
}
