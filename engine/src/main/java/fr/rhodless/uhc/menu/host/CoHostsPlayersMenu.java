package fr.rhodless.uhc.menu.host;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@RequiredArgsConstructor
public class CoHostsPlayersMenu extends PaginatedMenu {
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Co-Hosts";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new AddButton());
        for (UUID coHost : GameAPI.getGameHandler().getCoHosts()) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(coHost);
            if (offlinePlayer == null) continue;
            buttons.put(buttons.size(), new RemoveButton(offlinePlayer));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    private static class AddButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Heads.LIME_PLUS.toItemStack()).setName("§e§lAjouter un joueur").setLore(
                    "§fPermet d'ajouter un joueur à la",
                    "§fliste des §aco-hosts§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            player.closeInventory();
            player.sendMessage(CC.prefix("§fUtilisez la commande §e/h add <joueur>§f."));
        }
    }

    @RequiredArgsConstructor
    private static class RemoveButton extends Button {
        private final OfflinePlayer coHost;

        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(3).setSkullOwner(coHost.getName()).setName("§e§l" + coHost.getName()).setLore(
                    "§fLe joueur §a" + coHost.getName() + "§f fait",
                    "§fpartie des §aco-hosts§f.",
                    "",
                    "§6§l» §eCliquez-ici pour le retirer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameAPI.getGameHandler().getCoHosts().remove(coHost.getUniqueId());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
