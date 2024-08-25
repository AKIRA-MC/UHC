package fr.akiramc.uhc.team;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;

import java.util.Collection;
import java.util.UUID;

public interface TeamHandler {
    Team getTeam(UUID uuid);

    Collection<Team> getTeams();

    Team createTeam(String name, ChatColor color, String symbol, boolean invisible);

    boolean hasTeams();

}
