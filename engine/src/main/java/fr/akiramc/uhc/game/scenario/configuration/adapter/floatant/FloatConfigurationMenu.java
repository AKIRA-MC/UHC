package fr.akiramc.uhc.game.scenario.configuration.adapter.floatant;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.configuration.list.floatant.FloatConfiguration;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class FloatConfigurationMenu extends Menu {
    public static final DecimalFormat FORMAT = new DecimalFormat("#.#");

    private final GameEngine gameEngine;

    private final Menu oldMenu;
    private final FloatConfiguration floatConfiguration;

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        FloatConfiguration.FloatConfigurationType type = floatConfiguration.getType();
        buttons.put(10, new RemoveValue(DyeColor.RED, ChatColor.RED, -type.getMax()));
        buttons.put(11, new RemoveValue(DyeColor.ORANGE, ChatColor.GOLD, -type.getNormal()));
        buttons.put(12, new RemoveValue(DyeColor.YELLOW, ChatColor.YELLOW, -type.getMin()));

        buttons.put(13, new DisplayButton(floatConfiguration.toItemStack()));

        buttons.put(14, new AddValue(DyeColor.LIGHT_BLUE, ChatColor.AQUA, type.getMin()));
        buttons.put(15, new AddValue(DyeColor.LIME, ChatColor.GREEN, type.getNormal()));
        buttons.put(16, new AddValue(DyeColor.GREEN, ChatColor.DARK_GREEN, type.getMax()));

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return floatConfiguration.getName();
    }

    @RequiredArgsConstructor
    private class RemoveValue extends Button {
        private final DyeColor color;
        private final ChatColor chatColor;
        private final float value;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BANNER).setBannerColor(DyeColor.WHITE)
                    .addBannerPattern(new Pattern(color, PatternType.STRIPE_MIDDLE))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_TOP))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.BORDER))
                    .setName(chatColor.toString() + FORMAT.format(value))
                    .hideItemFlags()
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (floatConfiguration.getValue() + value <= floatConfiguration.minValue()) {
                playFail(player);
                floatConfiguration.setValue(floatConfiguration.minValue());
                return;
            }

            floatConfiguration.setValue((floatConfiguration.getValue() + value));
        }
    }

    @RequiredArgsConstructor
    private class AddValue extends Button {
        private final DyeColor color;
        private final ChatColor chatColor;
        private final float value;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BANNER).setBannerColor(DyeColor.WHITE)
                    .addBannerPattern(new Pattern(color, PatternType.STRIPE_CENTER))
                    .addBannerPattern(new Pattern(color, PatternType.STRIPE_MIDDLE))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_TOP))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.BORDER))
                    .setName(chatColor + "+" + FORMAT.format(value))
                    .hideItemFlags()
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (floatConfiguration.getValue() + value > floatConfiguration.maxValue() && floatConfiguration.maxValue() != -1) {
                playFail(player);
                floatConfiguration.setValue(floatConfiguration.maxValue());
                return;
            }

            floatConfiguration.setValue((floatConfiguration.getValue() + value));
        }
    }
}
