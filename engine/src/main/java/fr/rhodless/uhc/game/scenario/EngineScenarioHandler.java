package fr.rhodless.uhc.game.scenario;

import com.hazelcast.collection.impl.collection.operations.CollectionOperation;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.GameHandler;
import fr.rhodless.uhc.game.scenario.list.*;
import lombok.Getter;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
public class EngineScenarioHandler implements ScenarioHandler {
    private final GameHandler gameHandler;

    private final List<Scenario> scenarios = new ArrayList<>();

    public EngineScenarioHandler(GameHandler gameHandler) {
        this.gameHandler = gameHandler;
        this.registerScenarios();
    }

    private void registerScenarios() {
        this.registerScenario(new BetaZombieScenario());
        this.registerScenario(new CatEyesScenario());
        this.registerScenario(new CutCleanScenario());
        this.registerScenario(new HasteyBoysScenario());
        this.registerScenario(new SafeMinersScenario());
        this.registerScenario(new TimberScenario());
        this.registerScenario(new IntoInventoryScenario());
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
        gameHandler.getGameConfiguration().getEnabledScenarios().add(scenario);
    }

    @Override
    public void removeEnabledScenario(Scenario scenario) {
        gameHandler.getGameConfiguration().getEnabledScenarios().remove(scenario);
    }

    @Override
    public Collection<Scenario> getScenarios() {
        return Collections.unmodifiableCollection(scenarios);
    }
}
