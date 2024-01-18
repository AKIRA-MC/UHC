package fr.akiramc.uhc.team;

import java.util.Collection;
import java.util.UUID;

public interface TeamHandler {
    Team getTeam(UUID uuid);

    Collection<Team> getTeams();
}
