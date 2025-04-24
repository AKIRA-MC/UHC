package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class HasteyBoysScenario extends WrappedScenario {
    public HasteyBoysScenario(GameEngine gameEngine) {
        super(gameEngine);
    }

    @Override
    public String getName() {
        return "HasteyBoys";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7Tous les outils que vous",
                "§7craftez seront §bEfficiency 3",
                "§7et §bUnbreaking 3§7."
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
        return EngineScenarioType.MINING;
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
