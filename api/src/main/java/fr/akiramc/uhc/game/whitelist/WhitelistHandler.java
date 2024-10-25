package fr.akiramc.uhc.game.whitelist;

import java.util.Collection;

public interface WhitelistHandler {
    boolean isWhitelist();

    void setWhitelist(boolean whitelist);

    Collection<WhitelistPlayer> getWhitelistedPlayers();

    boolean isWhitelisted(String name, WhitelistPlayer.WhitelistState exludeState);

    boolean isWhitelisted(String name);

    void addWhitelisted(String name, WhitelistPlayer.WhitelistState state);

    void removeWhitelisted(String name);

    void clearWhitelist(WhitelistPlayer.WhitelistState excludeState);

    void clearWhitelist();
}
