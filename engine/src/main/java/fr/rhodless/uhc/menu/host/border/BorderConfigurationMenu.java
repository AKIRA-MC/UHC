package fr.rhodless.uhc.menu.host.border;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.menu.host.border.list.FinalBorderMenu;
import fr.rhodless.uhc.menu.host.border.list.InitialBorderMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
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
public class BorderConfigurationMenu extends GlassMenu {
    private final Menu oldMenu;

    @Override
    public int getGlassColor() {
        return 2;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new ChangeInitialBorderButton());
        buttons.put(13, new ChangeFinalBorderButton());
        buttons.put(14, new ChangeBorderSpeedButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player paramPlayer) {
        return "Configuration de la bordure";
    }

    private class ChangeInitialBorderButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getInitialBorderItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new InitialBorderMenu(new BorderConfigurationMenu(oldMenu)));
        }
    }

    private class ChangeFinalBorderButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getFinalBorderItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new FinalBorderMenu(new BorderConfigurationMenu(oldMenu)));
        }
    }

    private class ChangeBorderSpeedButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getBorderBlocksPerSecondItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new BorderConfigurationMenu(oldMenu));
        }
    }

    public static ItemBuilder getInitialBorderItem() {
        return new ItemBuilder(Material.STAINED_GLASS).setDurability(9).setName("§e§lBordure initial").setLore(
                "§fPermet de §aconfigurer §fla bordure",
                "§finitiale.",
                "",
                "§8▎ §fBordure : §a" + "±" + GameAPI.getGameHandler().getGameConfiguration().getBorder().getInitialBorder(),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getFinalBorderItem() {
        return new ItemBuilder(Material.STAINED_GLASS).setDurability(14).setName("§e§lBordure finale").setLore(
                "§fPermet de §aconfigurer §fla bordure",
                "§ffinale.",
                "",
                "§8▎ §fBordure : §a" + "±" + GameAPI.getGameHandler().getGameConfiguration().getBorder().getFinalBorder(),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getBorderBlocksPerSecondItem() {
        return new ItemBuilder(Material.WATCH).setName("§e§lVitesse").setLore(
                "§fPermet de §aconfigurer §fla bordure",
                "§ffinale.",
                "",
                "§8▎ §fBordure : §a" + GameAPI.getGameHandler().getGameConfiguration().getBorder().getBorderBlockPerSecond() + " b/s",
                "",
                CC.CLICK_ME
        );
    }
}
