package fr.rhodless.uhc.game.cycle;

public enum CycleState {
    DAY("Jour"),
    NIGHT("Nuit");

    private final String name;

    /**
     * Permet de créer un cycle.
     *
     * @param name le nom du cycle
     */
    CycleState(String name) {
        this.name = name;
    }

    /**
     * Permet de récupérer le nom du cycle.
     *
     * @return le nom du cycle
     */
    public String getName() {
        return name;
    }
}
