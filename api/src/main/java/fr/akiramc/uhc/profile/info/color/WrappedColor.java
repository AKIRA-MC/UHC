package fr.akiramc.uhc.profile.info.color;

import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.DyeColor;

public enum WrappedColor {
    WHITE("Blanc", ChatColor.WHITE, Color.WHITE, DyeColor.WHITE),
    ORANGE("Orange", ChatColor.GOLD, Color.ORANGE, DyeColor.ORANGE),
    MAGENTA("Violet", ChatColor.LIGHT_PURPLE, Color.FUCHSIA, DyeColor.MAGENTA),
    AQUA("Bleu", ChatColor.AQUA, Color.AQUA, DyeColor.LIGHT_BLUE),
    YELLOW("Jaune", ChatColor.YELLOW, Color.YELLOW, DyeColor.YELLOW),
    LIME("Vert", ChatColor.GREEN, Color.LIME, DyeColor.LIME),
    PINK("Rose", ChatColor.LIGHT_PURPLE, Color.FUCHSIA, DyeColor.PINK),
    GRAY("Gris", ChatColor.GRAY, Color.GRAY, DyeColor.GRAY),
    CYAN("Cyan", ChatColor.DARK_AQUA, Color.TEAL, DyeColor.CYAN),
    RED("Rouge", ChatColor.RED, Color.RED, DyeColor.RED);

    private final String name;
    private final ChatColor chatColor;
    private final Color color;
    private final DyeColor dyeColor;

    WrappedColor(String name, ChatColor chatColor, Color color, DyeColor dyeColor) {
        this.name = name;
        this.chatColor = chatColor;
        this.color = color;
        this.dyeColor = dyeColor;
    }

    public String getName() {
        return name;
    }

    public ChatColor getChatColor() {
        return chatColor;
    }

    public Color getColor() {
        return color;
    }

    public DyeColor getDyeColor() {
        return dyeColor;
    }
}
