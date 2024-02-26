package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.scenario.configuration.number.NumberConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.number.NumberConfigurationType;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class MasterLevelScenario extends WrappedScenario {
    public MasterLevelScenario(GameEngine gameEngine) {
        super(gameEngine, new LevelConfiguration(gameEngine));
    }

    @Override
    public String getName() {
        return "MasterLevel";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7Tous les §ajoueurs§7 commencent",
                "§7avec un grand nombre de §bniveaux§f."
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
        public LevelConfiguration(GameEngine gameEngine) {
            super(gameEngine, 1000, "xp");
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
                    "§7Le nombre de §aniveaux§7 avec",
                    "§7lequel les §ajoueurs§7 commencent."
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
