package fr.akiramc.uhc.game.scenario;

import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class Scenario implements Listener {
    private final List<ScenarioConfiguration> configurations = new ArrayList<>();

    public Scenario(ScenarioConfiguration scenarioConfiguration, ScenarioConfiguration... configurations) {
        this.configurations.addAll(List.of(configurations));
        this.configurations.add(scenarioConfiguration);
    }

    public Scenario() {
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
