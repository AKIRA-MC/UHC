package fr.akiramc.uhc.game.configuration.menu.border.list;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.list.ConfigurationBorder;
import fr.akiramc.uhc.game.configuration.menu.border.BorderConfigurationMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class InitialBorderMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(10, new RemoveValue(DyeColor.RED, ChatColor.RED, -250));
        buttons.put(11, new RemoveValue(DyeColor.ORANGE, ChatColor.GOLD, -100));
        buttons.put(12, new RemoveValue(DyeColor.YELLOW, ChatColor.YELLOW, -50));

        buttons.put(13, new DisplayButton(BorderConfigurationMenu.getInitialBorderItem(gameEngine).toItemStack()));

        buttons.put(14, new AddValue(DyeColor.LIGHT_BLUE, ChatColor.AQUA, 50));
        buttons.put(15, new AddValue(DyeColor.LIME, ChatColor.GREEN, 100));
        buttons.put(16, new AddValue(DyeColor.GREEN, ChatColor.DARK_GREEN, 250));

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return "Bordure Initiale";
    }

    @RequiredArgsConstructor
    private class RemoveValue extends Button {
        private final DyeColor color;
        private final ChatColor chatColor;
        private final int value;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BANNER).setBannerColor(DyeColor.WHITE)
                    .addBannerPattern(new Pattern(color, PatternType.STRIPE_MIDDLE))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_TOP))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.BORDER))
                    .setName(chatColor.toString() + value + " blocks")
                    .hideItemFlags()
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            ConfigurationBorder border = gameEngine.getGameHandler().getGameConfiguration().getBorder();

            if (border.getInitialBorder() + value <= 100) {
                playFail(player);
                border.setInitialBorder(100);
                return;
            }

            border.setInitialBorder(border.getInitialBorder() + value);
        }
    }

    @RequiredArgsConstructor
    private class AddValue extends Button {
        private final DyeColor color;
        private final ChatColor chatColor;
        private final int value;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BANNER).setBannerColor(DyeColor.WHITE)
                    .addBannerPattern(new Pattern(color, PatternType.STRIPE_CENTER))
                    .addBannerPattern(new Pattern(color, PatternType.STRIPE_MIDDLE))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_TOP))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.BORDER))
                    .setName(chatColor + "+" + value + " blocks")
                    .hideItemFlags()
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            ConfigurationBorder border = gameEngine.getGameHandler().getGameConfiguration().getBorder();

            if (border.getInitialBorder() + value > 2000) {
                playFail(player);
                border.setInitialBorder(2000);
                return;
            }

            border.setInitialBorder(border.getInitialBorder() + value);
        }
    }
}
