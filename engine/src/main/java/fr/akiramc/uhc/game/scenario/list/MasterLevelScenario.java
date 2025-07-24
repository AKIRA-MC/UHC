package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.scenario.configuration.list.number.NumberConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class MasterLevelScenario extends WrappedScenario {
    public MasterLevelScenario(GameEngine gameEngine) {
        super(gameEngine, new LevelConfiguration(1000));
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
        return EngineScenarioType.MINING;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @Override
    public void onGameStart() {
        Bukkit.getOnlinePlayers().forEach(
                player -> gameEngine.getProfileHandler().getProfile(player).setLevel(
                        this.getConfiguration(LevelConfiguration.class).getValue()
                )
        );
    }

    @Getter
    @Setter
    private static class LevelConfiguration extends NumberConfiguration {
        public LevelConfiguration(int defaultValue) {
            super("Niveaux", "xp", defaultValue);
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
