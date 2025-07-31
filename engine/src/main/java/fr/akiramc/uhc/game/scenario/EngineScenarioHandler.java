package fr.akiramc.uhc.game.scenario;

import fr.akiramc.shared.API;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.mongo.adapters.ScenarioTypeAdapter;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.adapter.ScenarioAdapter;
import fr.akiramc.uhc.game.scenario.configuration.adapter.bool.BooleanScenarioAdapter;
import fr.akiramc.uhc.game.scenario.configuration.adapter.floatant.FloatScenarioAdapter;
import fr.akiramc.uhc.game.scenario.configuration.adapter.number.NumberScenarioAdapter;
import fr.akiramc.uhc.game.scenario.configuration.adapter.timer.TimerScenarioAdapter;
import fr.akiramc.uhc.game.scenario.configuration.list.bool.BooleanConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.list.floatant.FloatConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.list.number.NumberConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.list.timer.TimerConfiguration;
import fr.akiramc.uhc.game.scenario.list.*;
import lombok.Getter;
import org.bukkit.Bukkit;

import java.util.*;

@Getter
public class EngineScenarioHandler implements ScenarioHandler {
    private final GameEngine gameEngine;
    private final GameHandler gameHandler;

    private final List<Scenario> scenarios = new ArrayList<>();

    private final Map<Class<? extends ScenarioConfiguration>, ScenarioAdapter<?>> adapters = new HashMap<>();

    public EngineScenarioHandler(GameEngine gameEngine, GameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;

        ProtocolHandler protocolHandler = API.getProtocolHandler();
        protocolHandler.registerTypeAdapter(Scenario.class, new ScenarioTypeAdapter(gameEngine));

        this.registerAdapters();
        this.registerScenarios();
    }

    private void registerAdapters() {
        this.registerAdapter(TimerConfiguration.class, new TimerScenarioAdapter(gameEngine));
        this.registerAdapter(NumberConfiguration.class, new NumberScenarioAdapter(gameEngine));
        this.registerAdapter(FloatConfiguration.class, new FloatScenarioAdapter(gameEngine));
        this.registerAdapter(BooleanConfiguration.class, new BooleanScenarioAdapter(gameEngine));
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
        this.registerScenario(new BareBonesScenario(gameEngine));
        this.registerScenario(new GoneFishingScenario(gameEngine));
        this.registerScenario(new SkyHighScenario(gameEngine));
        this.registerScenario(new NoFallScenario(gameEngine));
        this.registerScenario(new XenophobiaScenario(gameEngine));
        this.registerScenario(new MasterLevelScenario(gameEngine));
        this.registerScenario(new NoSwordScenario(gameEngine));
        this.registerScenario(new BowlessScenario(gameEngine));
        this.registerScenario(new BloodDiamondScenario(gameEngine));
        this.registerScenario(new BloodEnchantsScenario(gameEngine));
        this.registerScenario(new MysteryTeamsScenario(gameEngine));
        this.registerScenario(new AssignsScenario(gameEngine));
        this.registerScenario(new TimeBombScenario(gameEngine));
        this.registerScenario(new ArmorEnchantsScenario(gameEngine));
        this.registerScenario(new BookDisenchantScenario(gameEngine));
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
    public <T extends ScenarioConfiguration> void registerAdapter(Class<T> configurationClass, ScenarioAdapter<T> adapter) {
        if (adapters.containsKey(configurationClass)) {
            throw new IllegalArgumentException("Adapter already registered for " + configurationClass.getSimpleName());
        }

        adapters.put(configurationClass, adapter);
    }

    @Override
    public ScenarioAdapter<ScenarioConfiguration> getAdapter(Class<? extends ScenarioConfiguration> configurationClass) {
        return adapters.entrySet().stream().filter(entry -> entry.getKey().isAssignableFrom(configurationClass))
                .map(entry -> (ScenarioAdapter<ScenarioConfiguration>) entry.getValue())
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No adapter registered for " + configurationClass.getSimpleName()));
    }

    @Override
    public Collection<Scenario> getEnabledScenarios() {
        return Collections.unmodifiableCollection(gameHandler.getGameConfiguration().getEnabledScenarios());
    }

    @Override
    public Collection<Scenario> getScenarios(ScenarioType scenarioType) {
        return this.scenarios.stream().filter(scenario -> scenario.getCategory().equals(scenarioType)).toList();
    }

    @Override
    public void addEnabledScenario(Scenario scenario) {
        gameHandler.getGameConfiguration().addEnabledScenario(scenario);
        scenario.onEnable();
    }

    @Override
    public void removeEnabledScenario(Scenario scenario) {
        gameHandler.getGameConfiguration().removeEnabledScenario(scenario);
        scenario.onDisable();
    }

    @Override
    public Collection<Scenario> getScenarios() {
        return Collections.unmodifiableCollection(scenarios);
    }

    @Override
    public <T extends Scenario> T getEnabledScenario(Class<T> scenarioClass) {
        return getEnabledScenarios().stream().filter(scenarioClass::isInstance)
                .map(scenarioClass::cast).findFirst().orElse(null);
    }
}
