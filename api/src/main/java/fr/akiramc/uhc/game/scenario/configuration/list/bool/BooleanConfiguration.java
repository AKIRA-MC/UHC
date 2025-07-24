package fr.akiramc.uhc.game.scenario.configuration.list.bool;

import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;

public abstract class BooleanConfiguration implements ScenarioConfiguration {
    private final String name;
    private boolean value;

    public BooleanConfiguration(String name, boolean defaultValue) {
        this.name = name;
        this.value = defaultValue;
    }

    @Override
    public String getName() {
        return name;
    }

    public boolean getValue() {
        return value;
    }

    public void setValue(boolean value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value ? "§aActivé" : "§cDésactivé";
    }
}