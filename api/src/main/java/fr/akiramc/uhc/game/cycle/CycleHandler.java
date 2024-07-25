package fr.akiramc.uhc.game.cycle;

public interface CycleHandler {
    CycleState getCycleState();

    void setCycleState(CycleState cycleState);

    void onNight();

    void onDay();

    CycleState getToEdit();

    void setToEdit(CycleState cycleState);
}
