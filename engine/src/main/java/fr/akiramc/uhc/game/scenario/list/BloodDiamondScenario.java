package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.configuration.floatant.FloatConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.floatant.FloatConfigurationType;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class BloodDiamondScenario extends Scenario {
    public BloodDiamondScenario() {
        super(new DamageConfiguration());
    }

    @Override
    public String getName() {
        return "BloodDiamond";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§fEn minant un §ediamant§f, vous perdrez",
                "§fde la §cvie§f."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.DIAMOND);
    }

    @Override
    public ScenarioType getCategory() {
        return ScenarioType.MINING;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return false;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() == Material.DIAMOND_ORE) {
            GameAPI.getProfileHandler().getProfile(event.getPlayer())
                    .removeHealth(this.getConfiguration(DamageConfiguration.class).getValue() * 2F);
        }
    }

    private static class DamageConfiguration extends FloatConfiguration {
        public DamageConfiguration() {
            super(0.5F, "§4❤");
        }

        @Override
        public ChatColor getColor() {
            return ChatColor.RED;
        }

        @Override
        public String getName() {
            return "Dégâts";
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.DIAMOND);
        }

        @Override
        public List<String> getDescription() {
            return List.of(
                    "§fDégâts infligés par le §ediamant§f."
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
