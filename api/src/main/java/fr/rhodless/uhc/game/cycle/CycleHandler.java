package fr.rhodless.uhc.game.cycle;

public interface CycleHandler {
    /**
     * Permet de récupérer le cycle actuel.
     *
     * @return le cycle actuel
     */
    CycleState getCycleState();

    /**
     * Permet de définir le cycle actuel.
     *
     * @param cycleState le cycle actuel
     */
    void setCycleState(CycleState cycleState);

    /**
     * Cette méthode est appelée lors du début de la partie.
     */
    void startCycleRunnable();

    /**
     * Cette méthode permet de changer le prochain cycle.
     * Par exemple si le cycle en paramètre est la nuit, alors la prochaine nuit sera en réalité un jour.
     *
     * @param cycleState le cycle à changer
     */
    void changeNextCycle(CycleState cycleState);

    /**
     * Cette méthode est appelée lorsque le cycle devient la nuit.
     */
    void onNight();

    /**
     * Cette méthode est appelée lorsque le cycle devient le jour.
     */
    void onDay();
}
