package fr.akiramc.uhc.game.group;

import lombok.Getter;

import java.util.*;

@Getter
public class EngineGroup implements Group {

    private final List<UUID> players = new ArrayList<>();

    @Override
    public Collection<UUID> getPlayers() {
        return Collections.unmodifiableList(players);
    }
}
