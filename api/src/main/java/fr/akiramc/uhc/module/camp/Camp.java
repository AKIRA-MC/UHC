package fr.akiramc.uhc.module.camp;

import fr.akiramc.uhc.game.team.Team;
import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;

public interface Camp {
    String getName();

    ChatColor getColor();

    ChatColor getDarkColor();

    ItemStack getDisplay();

    boolean isSolo();

    boolean isDisplayAsSolo();

    Team getTeam();
}
