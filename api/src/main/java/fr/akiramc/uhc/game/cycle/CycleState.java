package fr.akiramc.uhc.game.cycle;

public enum CycleState {
    DAY("Jour"),
    NIGHT("Nuit");

    private final String name;

    CycleState(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
