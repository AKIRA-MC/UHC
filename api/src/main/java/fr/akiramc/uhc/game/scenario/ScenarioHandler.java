package fr.akiramc.uhc.game.scenario;

import java.util.Collection;

public interface ScenarioHandler {
    Collection<Scenario> getScenarios();

    Collection<Scenario> getEnabledScenarios();

    void addEnabledScenario(Scenario scenario);

    void removeEnabledScenario(Scenario scenario);

    void registerScenario(Scenario scenario);

    boolean isEnabled(Class<? extends Scenario> scenario);

    void handleStart();
}
