package fr.rhodless.uhc.game.scenario.list;

import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.game.scenario.ScenarioType;
import org.bukkit.Material;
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
