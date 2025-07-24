package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.list.number.NumberConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class ArmorEnchantsScenario extends WrappedScenario {

    public ArmorEnchantsScenario(GameEngine gameEngine) {
        super(gameEngine, new ProtectionConfiguration());
    }

    private static final List<Material> ITEMS = Arrays.asList(
            Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE, Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS,
            Material.GOLD_HELMET, Material.GOLD_CHESTPLATE, Material.GOLD_LEGGINGS, Material.GOLD_BOOTS,
            Material.IRON_HELMET, Material.IRON_CHESTPLATE, Material.IRON_LEGGINGS, Material.IRON_BOOTS,
            Material.CHAINMAIL_HELMET, Material.CHAINMAIL_CHESTPLATE, Material.CHAINMAIL_LEGGINGS, Material.CHAINMAIL_BOOTS,
            Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS
    );


    @Override
    public String getName() {
        return "ArmorEnchants";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7Toutes les armures craftées",
                "§7seront §benchantées §7avec",
                "§bProtection"
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.DIAMOND_HELMET);
    }

    @Override
    public ScenarioType getCategory() {
        return EngineScenarioType.GAMEPLAY;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @Override
    public List<ScenarioConfiguration> getConfigurations() {
        return List.of(new ProtectionConfiguration());
    }

    @EventHandler
    public void onItemCraft(PrepareItemCraftEvent event) {
        var itemType = event.getRecipe().getResult().getType();

        if (ITEMS.contains(itemType)) {
            var protectionConfig = getConfiguration(ProtectionConfiguration.class).getValue();

            var item = event.getInventory().getResult();
            var itemMeta = item.getItemMeta();

            itemMeta.addEnchant(Enchantment.PROTECTION_ENVIRONMENTAL, protectionConfig, true);
            item.setItemMeta(itemMeta);

            event.getInventory().setResult(item);
        }
    }

    @Getter
    @Setter
    private static class ProtectionConfiguration extends NumberConfiguration {
        public ProtectionConfiguration() {
            super("Protection", "", 1);
        }

        @Override
        public int minValue() {
            return 1;
        }

        @Override
        public int maxValue() {
            return 4;
        }

        @Override
        public NumberConfigurationType getType() {
            return NumberConfigurationType.NORMAL;
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.ENCHANTED_BOOK);
        }

        @Override
        public List<String> getDescription() {
            return List.of(
                    "§7Niveau de §bProtection",
                    "§7des armures enchantées",
                    "§7lors du craft."
            );
        }
    }
}
