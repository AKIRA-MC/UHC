package fr.akiramc.uhc.module.camp;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;

public abstract class Camp {
    private final String name;
    private final ChatColor color;
    private final ChatColor darkColor;
    private final ItemStack display;
    private final boolean solo;
    private final boolean displayAsSolo;

    public Camp(String name, ChatColor color, ChatColor darkColor, ItemStack display, boolean solo, boolean displayAsSolo) {
        this.name = name;
        this.color = color;
        this.darkColor = darkColor;
        this.display = display;
        this.solo = solo;
        this.displayAsSolo = displayAsSolo;
    }

    public String getName() {
        return name;
    }

    public ChatColor getColor() {
        return color;
    }

    public ChatColor getDarkColor() {
        return darkColor;
    }

    public ItemStack getDisplay() {
        return display;
    }

    public boolean isSolo() {
        return solo;
    }

    public boolean isDisplayAsSolo() {
        return displayAsSolo;
    }

    @Override
    public String toString() {
        return "Camp{" +
                "name='" + name + '\'' +
                ", color=" + color +
                ", darkColor=" + darkColor +
                ", display=" + display +
                ", solo=" + solo +
                ", displayAsSolo=" + displayAsSolo +
                '}';
    }
}
