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

    /**
     * @param name    le nom du camp
     * @param color   la couleur du camp
     * @param darkColor   la couleur du camp
     * @param display l'item de présentation du camp
     * @param solo    si le camp est solo ou non
     * @param displayAsSolo si le camp doit être affiché comme un camp solo
     */
    public Camp(String name, ChatColor color, ChatColor darkColor, ItemStack display, boolean solo, boolean displayAsSolo) {
        this.name = name;
        this.color = color;
        this.darkColor = darkColor;
        this.display = display;
        this.solo = solo;
        this.displayAsSolo = displayAsSolo;
    }

    /**
     * Permet de récupérer le nom du camp.
     *
     * @return le nom du camp
     */
    public String getName() {
        return name;
    }

    /**
     * Permet de récupérer la couleur du camp.
     *
     * @return la couleur du camp
     */
    public ChatColor getColor() {
        return color;
    }

    public ChatColor getDarkColor() {
        return darkColor;
    }

    /**
     * Permet de récupérer l'item de présentation du camp.
     *
     * @return l'item de présentation du camp
     */
    public ItemStack getDisplay() {
        return display;
    }

    /**
     * Permet de savoir si le camp est solo ou non.
     *
     * @return si le camp est solo ou non
     */
    public boolean isSolo() {
        return solo;
    }

    public boolean isDisplayAsSolo() {
        return displayAsSolo;
    }
}
