package fr.rhodless.uhc.game.scenario.list;

import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.game.scenario.ScenarioType;
import fr.rhodless.uhc.game.scenario.configuration.number.NumberConfiguration;
import fr.rhodless.uhc.game.scenario.configuration.number.NumberConfigurationType;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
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
@Getter
public class SafeMinersScenario extends Scenario {
    public SafeMinersScenario() {
        super(new YLevelConfiguration());
    }

    @Override
    public String getName() {
        return "SafeMiners";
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
                "§fEn dessous d'une certaine couche, les joueurs",
                "§fne prendront §caucun dégât de lave§f."
        );
    }


    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.LAVA_BUCKET);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getEntity();

        if (isLavaDamage(event.getCause()) && player.getLocation().getY() < this.getConfiguration(YLevelConfiguration.class).getValue()) {
            event.setCancelled(true);
        }
    }

    private boolean isLavaDamage(EntityDamageEvent.DamageCause cause) {
        return cause == EntityDamageEvent.DamageCause.LAVA
                || cause == EntityDamageEvent.DamageCause.FIRE
                || cause == EntityDamageEvent.DamageCause.FIRE_TICK;
    }

    private static class YLevelConfiguration extends NumberConfiguration {
        public YLevelConfiguration() {
            super(40, "y");
        }

        @Override
        public String getName() {
            return "Couche";
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.LAVA_BUCKET);
        }

        @Override
        public List<String> getDescription() {
            return Arrays.asList(
                    "§fLa couche à partir de laquelle les joueurs",
                    "§fne prendront §caucun dégât de lave§f."
            );
        }

        @Override
        public int minValue() {
            return 30;
        }

        @Override
        public int maxValue() {
            return 50;
        }

        @Override
        public NumberConfigurationType getType() {
            return NumberConfigurationType.NORMAL;
        }
    }
}