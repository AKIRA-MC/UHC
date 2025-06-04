package fr.akiramc.uhc.game.team;

import java.util.Collection;
import java.util.UUID;

public interface TeamHandler {
    Team getTeam(String id);

    Collection<Team> getTeams();

    void addTeam(Team team);

    boolean hasTeams();

    void clearTeams();

    int getAliveTeams();
}
