package fr.rhodless.uhc.menu.host;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.config.GameConfiguration;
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

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@RequiredArgsConstructor
public class ChangeSlotsMenu extends GlassMenu {
    private final Menu oldMenu;

    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(10, new RemoveChangeSlotsValue(DyeColor.RED, ChatColor.RED, -10));
        buttons.put(11, new RemoveChangeSlotsValue(DyeColor.ORANGE, ChatColor.GOLD, -5));
        buttons.put(12, new RemoveChangeSlotsValue(DyeColor.YELLOW, ChatColor.YELLOW, -1));

        buttons.put(13, new HostConfigurationMenu.ChangeSlotsButton());

        buttons.put(14, new AddChangeSlotsValue(DyeColor.LIGHT_BLUE, ChatColor.AQUA, 1));
        buttons.put(15, new AddChangeSlotsValue(DyeColor.LIME, ChatColor.GREEN, 5));
        buttons.put(16, new AddChangeSlotsValue(DyeColor.GREEN, ChatColor.DARK_GREEN, 10));

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player paramPlayer) {
        return "Modifier les slots";
    }

    @RequiredArgsConstructor
    private static class RemoveChangeSlotsValue extends Button {
        private final DyeColor color;
        private final ChatColor chatColor;
        private final int value;

        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BANNER).setBannerColor(color)
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_MIDDLE))
                    .addBannerPattern(new Pattern(color, PatternType.BORDER))
                    .setName(chatColor.toString() + value)
                    .hideItemFlags()
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = GameAPI.getGameHandler().getGameConfiguration();
            if (gameConfiguration.getSlots() + value <= 2) {
                playFail(player);
                gameConfiguration.setSlots(2);
                return;
            }

            gameConfiguration.setSlots(gameConfiguration.getSlots() + value);
        }
    }

    @RequiredArgsConstructor
    private static class AddChangeSlotsValue extends Button {
        private final DyeColor color;
        private final ChatColor chatColor;
        private final int value;

        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BANNER).setBannerColor(color)
                    // basic cross
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_MIDDLE))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_CENTER))
                    .addBannerPattern(new Pattern(color, PatternType.BORDER))
                    .addBannerPattern(new Pattern(color, PatternType.STRIPE_TOP))
                    .addBannerPattern(new Pattern(color, PatternType.STRIPE_BOTTOM))
                    .setName(chatColor + "+" + value)
                    .hideItemFlags()
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = GameAPI.getGameHandler().getGameConfiguration();
            if (gameConfiguration.getSlots() + value > 60) {
                playFail(player);
                gameConfiguration.setSlots(60);
                return;
            }

            gameConfiguration.setSlots(gameConfiguration.getSlots() + value);
        }
    }
}
