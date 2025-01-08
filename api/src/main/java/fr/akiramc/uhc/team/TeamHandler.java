package fr.akiramc.uhc.team;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public interface TeamHandler {
    Team getTeam(UUID uuid);

    Collection<Team> getTeams();

    Team createTeam(String name, ChatColor color, String symbol, boolean invisible);

    boolean hasTeams();
}
