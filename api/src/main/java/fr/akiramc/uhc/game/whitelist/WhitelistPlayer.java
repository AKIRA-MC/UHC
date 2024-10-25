package fr.akiramc.uhc.game.whitelist;

public interface WhitelistPlayer {
    String getName();

    WhitelistState getState();

    enum WhitelistState {
        AUTOMATIC,
        MANUAL,
    }
}
