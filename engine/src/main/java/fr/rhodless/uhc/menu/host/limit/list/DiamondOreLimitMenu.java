package fr.rhodless.uhc.menu.host.limit.list;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.button.DisplayButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.config.list.ConfigurationLimits;
import fr.rhodless.uhc.menu.host.limit.OreLimitMenu;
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
public class DiamondOreLimitMenu extends GlassMenu {
    private final Menu oldMenu;

    @Override
    public int getGlassColor() {
        return 9;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(10, new RemoveValue(DyeColor.RED, ChatColor.RED, -10));
        buttons.put(11, new RemoveValue(DyeColor.ORANGE, ChatColor.GOLD, -5));
        buttons.put(12, new RemoveValue(DyeColor.YELLOW, ChatColor.YELLOW, -1));

        buttons.put(13, new DisplayButton(OreLimitMenu.getDiamondItem().toItemStack()));

        buttons.put(14, new AddValue(DyeColor.LIGHT_BLUE, ChatColor.AQUA, 1));
        buttons.put(15, new AddValue(DyeColor.LIME, ChatColor.GREEN, 5));
        buttons.put(16, new AddValue(DyeColor.GREEN, ChatColor.DARK_GREEN, 10));

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player paramPlayer) {
        return "Limite de Diamant";
    }

    @RequiredArgsConstructor
    private static class RemoveValue extends Button {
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
            ConfigurationLimits limits = GameAPI.getGameHandler().getGameConfiguration().getLimits();
            if (limits.getDiamondLimit() + value <= 0) {
                playFail(player);
                limits.setDiamondLimit(0);
                return;
            }

            limits.setDiamondLimit(limits.getDiamondLimit() + value);
        }
    }

    @RequiredArgsConstructor
    private static class AddValue extends Button {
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
            ConfigurationLimits limits = GameAPI.getGameHandler().getGameConfiguration().getLimits();
            if (limits.getDiamondLimit() + value > 50) {
                playFail(player);
                limits.setDiamondLimit(50);
                return;
            }

            limits.setDiamondLimit(limits.getDiamondLimit() + value);
        }
    }
}
