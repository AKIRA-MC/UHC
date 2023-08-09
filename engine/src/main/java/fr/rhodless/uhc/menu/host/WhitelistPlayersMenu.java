package fr.rhodless.uhc.menu.host;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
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
public class WhitelistPlayersMenu extends PaginatedMenu {
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Joueurs whitelistés";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new AddToWhitelistButton());
        for (String whitelistedPlayer : GameAPI.getGameHandler().getWhitelistedPlayers()) {
            buttons.put(buttons.size(), new RemoveFromWhitelistButton(whitelistedPlayer));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    private static class AddToWhitelistButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Heads.LIME_PLUS.toItemStack()).setName("§e§lAjouter un joueur").setLore(
                    "§fPermet d'ajouter un joueur à ",
                    "§fla §awhitelist§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            player.closeInventory();
            player.performCommand("whitelist setup");
        }
    }

    @RequiredArgsConstructor
    private static class RemoveFromWhitelistButton extends Button {
        private final String whitelistedPlayer;

        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(3).setSkullOwner(whitelistedPlayer).setName("§e§l" + whitelistedPlayer).setLore(
                    "§fLe joueur §a" + whitelistedPlayer + "§f fait",
                    "§fpartie de la §awhitelist§f.",
                    "",
                    "§6§l» §eCliquez-ici pour le retirer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameAPI.getGameHandler().getWhitelistedPlayers().remove(whitelistedPlayer);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
