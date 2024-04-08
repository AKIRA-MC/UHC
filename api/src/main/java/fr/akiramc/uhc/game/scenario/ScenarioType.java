package fr.akiramc.uhc.game.scenario;

public enum ScenarioType {
    MINING("§aMinage"),
    COMBAT("§cCombat"),
    GAMEPLAY("§6Gameplay"),
    OTHER("§fAutre");

    private final String name;

    ScenarioType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
