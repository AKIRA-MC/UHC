package fr.rhodless.uhc.game.scenario.list;

import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.game.scenario.ScenarioType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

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
public class CatEyesScenario extends Scenario {
    @Override
    public String getName() {
        return "CatEyes";
    }

    @Override
    public ScenarioType getCategory() {
        return ScenarioType.MINING;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§fAu démarrage de la partie, §ctous les joueurs",
                "§fauront l'effet §9NightVision§f."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.SEA_LANTERN);
    }

    private final PotionEffect potionEffect = new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, false, false);

    @Override
    public void onGameStart() {
        Bukkit.getOnlinePlayers().forEach(player -> player.addPotionEffect(potionEffect));
    }


}
