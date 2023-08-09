package fr.rhodless.uhc.game.scenario.list;

import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.game.scenario.ScenarioType;
import fr.rhodless.uhc.game.scenario.configuration.number.NumberConfiguration;
import fr.rhodless.uhc.game.scenario.configuration.number.NumberConfigurationType;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;


public class MasterLevelScenario extends Scenario {
    public MasterLevelScenario() {
        super(new LevelConfiguration());
    }

    @Override
    public String getName() {
        return "MasterLevel";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§fTous les §ajoueurs§f commencent avec",
                "§fun grand nombre de §eniveaux§f."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.EXP_BOTTLE);
    }

    @Override
    public ScenarioType getCategory() {
        return ScenarioType.MINING;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    private static class LevelConfiguration extends NumberConfiguration {
        public LevelConfiguration() {
            super(1000, "Niveaux");
        }

        @Override
        public String getName() {
            return "Niveaux";
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.EXP_BOTTLE);
        }

        @Override
        public List<String> getDescription() {
            return Arrays.asList(
                    "§fLe nombre de §aniveaux§f avec lequel",
                    "§fles §ajoueurs§f commencent."
            );
        }

        @Override
        public int minValue() {
            return 1;
        }

        @Override
        public int maxValue() {
            return 2000;
        }

        @Override
        public NumberConfigurationType getType() {
            return NumberConfigurationType.EXTREME;
        }
    }
}
