package fr.akiramc.uhc.team;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public interface TeamHandler {
    Team getTeam(UUID uuid);

    Collection<Team> getTeams();

    void addTeam(Team team);

    boolean hasTeams();

    void clearTeams();
}
