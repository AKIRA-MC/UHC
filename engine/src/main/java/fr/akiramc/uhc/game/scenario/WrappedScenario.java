package fr.akiramc.uhc.game.scenario;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;

public abstract class WrappedScenario extends Scenario {
    protected transient final GameEngine gameEngine;

    public WrappedScenario(GameEngine gameEngine, ScenarioConfiguration scenarioConfiguration, ScenarioConfiguration... configurations) {
        super(scenarioConfiguration, configurations);
        this.gameEngine = gameEngine;
    }

    public WrappedScenario(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    // deserialization
    public WrappedScenario() {
        this.gameEngine = GameEngine.getInstance();
    }
}
