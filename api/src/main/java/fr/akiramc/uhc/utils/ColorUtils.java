package fr.akiramc.uhc.utils;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;

public class ColorUtils {

    public static String getAllNamesByColor(ChatColor color) {
        return switch (color) {
            case BLACK -> "Noir";
            case DARK_BLUE -> "Bleu foncé";
            case BLUE -> "Bleu";
            case DARK_GREEN -> "Vert foncé";
            case GREEN -> "Vert";
            case DARK_AQUA -> "Cyan";
            case AQUA -> "Bleu clair";
            case DARK_RED -> "Rouge foncé";
            case RED -> "Rouge";
            case DARK_PURPLE -> "Violet foncé";
            case GOLD -> "Orange";
            case DARK_GRAY -> "Gris foncé";
            case GRAY -> "Gris";
            case LIGHT_PURPLE -> "Rose clair";
            case YELLOW -> "Jaune";
            case WHITE -> "Blanc";
            default -> "Unknown";
        };
    }

    public static DyeColor getDyeByColor(ChatColor color) {
        return switch (color) {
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
