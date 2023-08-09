package fr.rhodless.uhc.game.scenario;

import fr.rhodless.uhc.game.scenario.configuration.ScenarioConfiguration;
import org.bukkit.event.Listener;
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
public abstract class Scenario implements Listener {
    private final List<ScenarioConfiguration> configurations;

    public Scenario(ScenarioConfiguration... configurations) {
        this.configurations = Arrays.asList(configurations);
    }

    /**
     * Permet de récupérer le nom du scénario.
     *
     * @return le nom du scénario
     */
    public abstract String getName();

    /**
     * Permet de récupérer la description du scénario.
     *
     * @return la description du scénario
     */
    public abstract List<String> getDescription();

    /**
     * Permet de récupérer l'item qui représente le scénario.
     * Cet item est affiché dans le menu des scénarios.
     *
     * @return l'item qui représente le scénario
     */
    public abstract ItemStack getIcon();

    /**
     * Permet de récupérer le type du scénario.
     *
     * @return le type du scénario
     */
    public abstract ScenarioType getCategory();

    /**
     * Permet de récupérer si le scénario est activé après le pvp.
     *
     * @return true si le scénario reste activé après le pvp
     */
    public abstract boolean isEnabledAfterPvP();

    public List<ScenarioConfiguration> getConfigurations() {
        return configurations;
    }

    public <T> T getConfiguration(Class<T> clazz) {
        return (T) configurations.stream().filter(configuration -> configuration.getClass().equals(clazz)).findFirst().orElse(null);
    }

    /**
     * Cette méthode est appelée lors du début de la partie.
     */
    public void onGameStart() {
    }
}
