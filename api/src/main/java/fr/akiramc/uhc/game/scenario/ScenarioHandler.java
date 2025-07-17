package fr.akiramc.uhc.game.scenario;

import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.adapter.ScenarioAdapter;

import java.util.Collection;

public interface ScenarioHandler {
    Collection<Scenario> getScenarios();

    Collection<Scenario> getEnabledScenarios();

    Collection<Scenario> getScenarios(ScenarioType scenarioType);

    void addEnabledScenario(Scenario scenario);

    void removeEnabledScenario(Scenario scenario);

    void registerScenario(Scenario scenario);

    boolean isEnabled(Class<? extends Scenario> scenario);

    void handleStart();

    <T extends ScenarioConfiguration> void registerAdapter(Class<T> configurationClass, ScenarioAdapter<T> adapter);

    ScenarioAdapter<ScenarioConfiguration> getAdapter(Class<? extends ScenarioConfiguration> configurationClass);

    <T extends Scenario> T getEnabledScenario(Class<T> scenarioClass);
}
