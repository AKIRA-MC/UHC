package fr.rhodless.uhc.game.scenario.list;

import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.game.scenario.ScenarioType;
import org.bukkit.Material;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.security.SecureRandom;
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
public class BetaZombieScenario extends Scenario {
    public static SecureRandom RANDOM = new SecureRandom();

    @Override
    public String getName() {
        return "BetaZombies";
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
                "§fLes zombies relâchent des plumes à leur",
                "§fmort avec un taux de drop d'une chance",
                "§csur trois§f."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.ROTTEN_FLESH);
    }

    private final ItemStack featherItem = new ItemStack(Material.FEATHER);

    @EventHandler
    public void onEntityDeath(EntityDeathEvent entityDeathEvent) {
        if (entityDeathEvent.getEntity() instanceof Zombie) {
            int p = RANDOM.nextInt(3);
            if (p == 1) {
                entityDeathEvent.getEntity().getWorld().dropItemNaturally(entityDeathEvent.getEntity().getLocation(), featherItem);
            }
        }
    }
}
