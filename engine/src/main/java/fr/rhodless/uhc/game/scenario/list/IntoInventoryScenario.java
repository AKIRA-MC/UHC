package fr.rhodless.uhc.game.scenario.list;

import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.game.scenario.ScenarioType;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class IntoInventoryScenario extends Scenario {
    @Override
    public String getName() {
        return "Into Inventory";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§fRajoute directement les §aminerais §fque",
                "§fvous minez dans votre §einventaire§f."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.CHEST);
    }

    @Override
    public ScenarioType getCategory() {
        return ScenarioType.MINING;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }
}
