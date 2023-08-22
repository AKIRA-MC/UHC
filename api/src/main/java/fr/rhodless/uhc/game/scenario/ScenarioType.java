package fr.rhodless.uhc.game.scenario;

public enum ScenarioType {
    MINING("§aMinage"),
    COMBAT("§cCombat"),
    GAMEPLAY("§6Gameplay"),
    OTHER("§fAutre");

    private final String name;

    /**
     * Permet de créer un type de scénario.
     *
     * @param name le nom du type de scénario
     */
    ScenarioType(String name) {
        this.name = name;
    }

    /**
     * Permet de récupérer le nom du type de scénario.
     *
     * @return le nom du type de scénario
     */
    public String getName() {
        return name;
    }
}
