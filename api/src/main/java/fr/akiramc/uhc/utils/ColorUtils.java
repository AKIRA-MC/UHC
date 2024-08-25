package fr.akiramc.uhc.utils;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;

public class ColorUtils {

    public static String getNameByColor(ChatColor color) {
        return switch (color) {
            case BLACK -> "Noir";
            case DARK_BLUE, BLUE -> "Bleu";
            case DARK_GREEN, GREEN -> "Vert";
            case DARK_AQUA, AQUA -> "Cyan";
            case DARK_RED, RED -> "Rouge";
            case DARK_PURPLE -> "Violet";
            case GOLD -> "Or";
            case DARK_GRAY, GRAY -> "Gris";
            case LIGHT_PURPLE -> "Rose";
            case YELLOW -> "Jaune";
            case WHITE -> "Blanc";
            default -> "Unknown";
        };
    }

    public static DyeColor getDyeByColor(ChatColor color) {
        return switch (color) {
            case BLACK -> DyeColor.BLACK;
            case DARK_BLUE, BLUE -> DyeColor.BLUE;
            case DARK_GREEN, GREEN -> DyeColor.LIME;
            case DARK_AQUA, AQUA -> DyeColor.LIGHT_BLUE;
            case DARK_RED, RED -> DyeColor.RED;
            case DARK_PURPLE -> DyeColor.PURPLE;
            case GOLD -> DyeColor.ORANGE;
            case DARK_GRAY, GRAY -> DyeColor.GRAY;
            case LIGHT_PURPLE -> DyeColor.PINK;
            case YELLOW -> DyeColor.YELLOW;
            case WHITE -> DyeColor.WHITE;
            default -> DyeColor.BLACK;
        };
    }

}
