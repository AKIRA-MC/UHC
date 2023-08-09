package fr.rhodless.uhc.menu.host.rates;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.menu.host.rates.list.AppleRateMenu;
import fr.rhodless.uhc.menu.host.rates.list.FlintRateMenu;
import fr.rhodless.uhc.menu.host.rates.list.PearlRateMenu;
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
public class DropRateMenu extends GlassMenu {
    private final Menu oldMenu;

    @Override
    public int getGlassColor() {
        return 12;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new AppleRateButton());
        buttons.put(13, new FlintRateButton());
        buttons.put(14, new PearlRateButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player paramPlayer) {
        return "Drop Rate";
    }

    private class AppleRateButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getAppleRateItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new AppleRateMenu(new DropRateMenu(oldMenu)));
        }
    }

    private class FlintRateButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getFlintRateItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new FlintRateMenu(new DropRateMenu(oldMenu)));
        }
    }

    private class PearlRateButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getEnderPearlRateItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new PearlRateMenu(new DropRateMenu(oldMenu)));
        }
    }

    public static ItemBuilder getAppleRateItem() {
        return new ItemBuilder(Material.APPLE).setName("§c§lApple Rate").setLore(
                "§fPermet de §aconfigurer §fle taux de",
                "§fpommes.",
                "",
                "§8▎ §fTaux actuel : §a" + GameAPI.getGameHandler().getGameConfiguration().getRates().getAppleRate() + "%",
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getFlintRateItem() {
        return new ItemBuilder(Material.FLINT).setName("§8§lFlint Rate").setLore(
                "§fPermet de §aconfigurer §fle taux de",
                "§fflint.",
                "",
                "§8▎ §fTaux actuel : §a" + GameAPI.getGameHandler().getGameConfiguration().getRates().getFlintRate() + "%",
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getEnderPearlRateItem() {
        return new ItemBuilder(Material.ENDER_PEARL).setName("§5§lPearl Rate").setLore(
                "§fPermet de §aconfigurer §fle taux d'ender",
                "§fpearl.",
                "",
                "§8▎ §fTaux actuel : §a" + GameAPI.getGameHandler().getGameConfiguration().getRates().getEnderPearlRate() + "%",
                "",
                CC.CLICK_ME
        );
    }
}
