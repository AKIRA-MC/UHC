package fr.akiramc.uhc.game.scenario;

import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public abstract class Scenario implements Listener {
    private final List<ScenarioConfiguration> configurations = new ArrayList<>();

    public Scenario(ScenarioConfiguration scenarioConfiguration, ScenarioConfiguration... configurations) {
        this.configurations.addAll(List.of(configurations));
        this.configurations.add(scenarioConfiguration);
    }

    public Scenario() {
    }

    public abstract String getName();

    public abstract List<String> getDescription();

    public abstract ItemStack getIcon();

    public abstract ScenarioType getCategory();

    public abstract boolean isEnabledAfterPvP();

    public List<ScenarioConfiguration> getConfigurations() {
        return configurations;
    }

    public <T> T getConfiguration(Class<T> clazz) {
        return (T) configurations.stream().filter(configuration -> configuration.getClass().equals(clazz)).findFirst().orElse(null);
    }

    public void onEnable() {

    }

    public List<Class<? extends Scenario>> getIncompatibleScenarios() {
        return List.of();
    }

    public void onDisable() {

    }

    public void onGameStart() {
    }

    public void onPreStart() {
    }
}
