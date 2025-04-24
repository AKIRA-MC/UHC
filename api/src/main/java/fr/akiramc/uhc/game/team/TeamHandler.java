package fr.akiramc.uhc.game.team;

import java.util.Collection;
import java.util.UUID;

public interface TeamHandler {
    Team getTeam(UUID uuid);

    Collection<Team> getTeams();

    void addTeam(Team team);

    boolean hasTeams();

    void clearTeams();
}
