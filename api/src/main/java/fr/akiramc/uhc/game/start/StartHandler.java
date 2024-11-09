package fr.akiramc.uhc.game.start;

public interface StartHandler {
    void startProcess(boolean instantStart);

    void startGame();

    boolean isStarting();

    void setStarting(boolean starting);
}
