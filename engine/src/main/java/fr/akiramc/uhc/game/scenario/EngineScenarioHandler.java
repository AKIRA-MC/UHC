package fr.akiramc.uhc.game.scenario;

import fr.akiramc.shared.API;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.scenario.list.*;
import fr.akiramc.uhc.configuration.mongo.adapters.ScenarioTypeAdapter;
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
        this.registerScenario(new BetaZombieScenario());
        this.registerScenario(new CatEyesScenario());
        this.registerScenario(new CutCleanScenario());
        this.registerScenario(new HasteyBoysScenario());
        this.registerScenario(new SafeMinersScenario());
        this.registerScenario(new TimberScenario());
        this.registerScenario(new GoneFishingScenario());
        this.registerScenario(new SkyHighScenario());
        this.registerScenario(new NoFallScenario());
        this.registerScenario(new MasterLevelScenario());
        this.registerScenario(new NoSwordScenario());
        this.registerScenario(new BloodDiamondScenario());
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
                Bukkit.getPluginManager().registerEvents(scenario, GameAPI.getPlugin());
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
