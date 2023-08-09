package fr.rhodless.uhc.menu.host.module;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.module.event.ModuleEvent;
import lombok.RequiredArgsConstructor;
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
public class ModuleEventsMenu extends PaginatedMenu {
    private final Menu oldMenu;

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Events";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (ModuleEvent event : GameAPI.getModuleHandler().getEvents()) {
            buttons.put(buttons.size(), new ModuleEventButton(event));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private static class ModuleEventButton extends Button {
        private final ModuleEvent event;

        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(event.getDisplay()).setName("§e§l" + event.getName()).setLore(
                    "§fPermet d'§aactiver §fou de §cdésactiver",
                    "§fl'évènement.",
                    "",
                    "§8▎ §fStatus : §a" + (event.isActive() ? "§aActivé" : "§cDésactivé"),
                    "",
                    "§6§l» §eCliquez-ici pour changer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            event.setActive(!event.isActive());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
