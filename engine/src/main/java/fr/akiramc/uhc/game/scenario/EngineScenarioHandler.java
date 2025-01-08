package fr.akiramc.uhc.game.scenario;

import fr.akiramc.shared.API;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.mongo.adapters.ScenarioTypeAdapter;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.scenario.list.*;
import lombok.Getter;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Getter
public class EngineScenarioHandler implements ScenarioHandler {
    private final GameEngine gameEngine;
    private final GameHandler gameHandler;

    private final List<Scenario> scenarios = new ArrayList<>();

    public EngineScenarioHandler(GameEngine gameEngine, GameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;

        ProtocolHandler protocolHandler = API.getProtocolHandler();
        protocolHandler.registerTypeAdapter(Scenario.class, new ScenarioTypeAdapter(gameEngine));

        this.registerScenarios();
    }

    private void registerScenarios() {
        this.registerScenario(new BetaZombieScenario(gameEngine));
        this.registerScenario(new CatEyesScenario(gameEngine));
        this.registerScenario(new CutCleanScenario(gameEngine));
        this.registerScenario(new FastMeltingScenario(gameEngine));
        this.registerScenario(new HasteyBoysScenario(gameEngine));
        this.registerScenario(new QuiverScenario(gameEngine));
        this.registerScenario(new SafeMinersScenario(gameEngine));
        this.registerScenario(new TimberScenario(gameEngine));
        this.registerScenario(new GoneFishingScenario(gameEngine));
        this.registerScenario(new SkyHighScenario(gameEngine));
        this.registerScenario(new NoFallScenario(gameEngine));
        this.registerScenario(new XenophobiaScenario(gameEngine));
        this.registerScenario(new MasterLevelScenario(gameEngine));
        this.registerScenario(new NoSwordScenario(gameEngine));
        this.registerScenario(new BloodDiamondScenario(gameEngine));
    }

    @Override
    public void registerScenario(Scenario scenario) {
        this.scenarios.add(scenario);
    }

    @Override
    public boolean isEnabled(Class<? extends Scenario> scenario) {
        return this.getEnabledScenarios().stream().anyMatch(scenario::isInstance);
    }

    @Override
    public void handleStart() {
        for (Scenario scenario : scenarios) {
            if (this.getEnabledScenarios().contains(scenario)) {
                scenario.onGameStart();
                Bukkit.getPluginManager().registerEvents(scenario, gameEngine);
            }
        }
    }

    @Override
    public Collection<Scenario> getEnabledScenarios() {
        return Collections.unmodifiableCollection(gameHandler.getGameConfiguration().getEnabledScenarios());
    }

    @Override
    public void addEnabledScenario(Scenario scenario) {
        gameHandler.getGameConfiguration().addEnabledScenario(scenario);
    }

    @Override
    public void removeEnabledScenario(Scenario scenario) {
        gameHandler.getGameConfiguration().removeEnabledScenario(scenario);
    }

    @Override
    public Collection<Scenario> getScenarios() {
        return Collections.unmodifiableCollection(scenarios);
    }
}
