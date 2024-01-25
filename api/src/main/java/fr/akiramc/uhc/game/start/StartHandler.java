package fr.akiramc.uhc.game.start;

public interface StartHandler {
    void startProcess();

    void startGame();

    boolean isStarting();

    void setStarting(boolean starting);
}
