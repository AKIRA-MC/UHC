package fr.akiramc.uhc.game.scenario;

import lombok.Getter;

public enum EngineScenarioType implements ScenarioType {
    MINING("§aMinage"),
    COMBAT("§cCombat"),
    GAMEPLAY("§6Gameplay"),
    OTHER("§fAutre");

    @Getter
    private final String name;

    EngineScenarioType(String name) {
        this.name = name;
    }
}
