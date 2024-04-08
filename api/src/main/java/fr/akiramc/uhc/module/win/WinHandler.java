package fr.akiramc.uhc.module.win;

import org.bukkit.Location;

public interface WinHandler {
    boolean isWon();

    void setWon(boolean won);

    void attemptWin();

    void spawnFireworks(Location location, int amount);
}
