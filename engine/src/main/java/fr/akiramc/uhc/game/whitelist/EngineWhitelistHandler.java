package fr.akiramc.uhc.game.whitelist;

import fr.akiramc.uhc.GameEngine;
import lombok.Getter;
import lombok.Setter;

import java.util.*;


@Getter
@Setter
public class EngineWhitelistHandler implements WhitelistHandler {
    private final GameEngine gameEngine;

    private boolean whitelist = true;
    private final List<EngineWhitelistPlayer> players = new ArrayList<>();

    private EngineWhitelistAutoInfo whitelistAutoInfo;

    public EngineWhitelistHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        this.whitelistAutoInfo = new EngineWhitelistAutoInfo(this);
    }

    @Override
    public boolean isWhitelisted(String target, WhitelistPlayer.WhitelistState excludeState) {
        return players.stream().anyMatch(player -> player.getName().equalsIgnoreCase(target) && player.getState() != excludeState);
    }

    @Override
    public boolean isWhitelisted(String target) {
        return players.stream().anyMatch(player -> player.getName().equalsIgnoreCase(target));
    }

    @Override
    public void addWhitelisted(String name, WhitelistPlayer.WhitelistState state) {
        if (state == WhitelistPlayer.WhitelistState.AUTOMATIC) {
            players.removeIf(player -> player.getName().equalsIgnoreCase(name));
        }

        players.add(new EngineWhitelistPlayer(name, state));
    }

    @Override
    public void removeWhitelisted(String name) {
        players.removeIf(player -> player.getName().equalsIgnoreCase(name));
    }

    @Override
    public void clearWhitelist(WhitelistPlayer.WhitelistState excludeState) {
        players.removeIf(player -> player.getState() != excludeState);
    }

    @Override
    public void clearWhitelist() {
        players.clear();
    }

    public Collection<WhitelistPlayer> getWhitelistedPlayers() {
        return Collections.unmodifiableCollection(players);
    }
}
