package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.scenario.configuration.list.floatant.FloatConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class BloodEnchantsScenario extends WrappedScenario {
    public BloodEnchantsScenario(GameEngine gameEngine) {
        super(gameEngine, new DamageConfiguration(0.5F));
    }

    @Override
    public String getName() {
        return "BloodEnchants";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7En §benchantant§7,",
                "§7vous perdrez de la §cvie§7."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.ENCHANTED_BOOK);
    }

    @Override
    public ScenarioType getCategory() {
        return EngineScenarioType.MINING;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @EventHandler
    public void onEnchant(EnchantItemEvent event) {
        gameEngine.getProfileHandler().getProfile(event.getEnchanter())
                .removeHealth(this.getConfiguration(DamageConfiguration.class).getValue() * 2F);
    }

    @Getter
    @Setter
    private static class DamageConfiguration extends FloatConfiguration {
        public DamageConfiguration(float defaultValue) {
            super("Dégâts", "§4❤", defaultValue);
        }

        @Override
        public ChatColor getColor() {
            return ChatColor.RED;
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.DIAMOND);
        }

        @Override
        public List<String> getDescription() {
            return List.of(
                    "§7Dégâts infligés par l'§enchant§7."
            );
        }

        @Override
        public float minValue() {
            return 0.5F;
        }

        @Override
        public float maxValue() {
            return 5F;
        }

        @Override
        public FloatConfigurationType getType() {
            return FloatConfigurationType.NORMAL;
        }
    }
}
