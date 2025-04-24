package fr.akiramc.uhc.game.team;

import java.util.UUID;

public class TeamMember {
    private final Team team;
    private final UUID uniqueId;

    public TeamMember(Team team, UUID uniqueId) {
        this.team = team;
        this.uniqueId = uniqueId;
    }

    public Team getTeam() {
        return team;
    }

    public UUID getUniqueId() {
        return uniqueId;
    }

}
