package fr.akiramc.uhc.module.camp;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;

public interface Camp {
    String getName();

    ChatColor getColor();

    ChatColor getDarkColor();

    ItemStack getDisplay();

    boolean isSolo();

    boolean isDisplayAsSolo();
}
