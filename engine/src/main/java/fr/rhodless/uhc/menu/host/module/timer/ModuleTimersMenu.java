package fr.rhodless.uhc.menu.host.module.timer;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.util.TimeUtil;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.module.timer.ModuleTimer;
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
public class ModuleTimersMenu extends PaginatedMenu {
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Module Timers";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (ModuleTimer timer : GameAPI.getModuleHandler().getTimers()) {
            buttons.put(buttons.size(), new TimerButton(timer));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private class TimerButton extends Button {
        private final ModuleTimer timer;

        @Override
        public ItemStack getItem(Player p0) {
            return getTimerItem(timer).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ChangeTimerMenu(timer, new ModuleTimersMenu(oldMenu)));
        }
    }

    public static ItemBuilder getTimerItem(ModuleTimer timer) {
        return new ItemBuilder(timer.getDisplay()).setName("§e§l" + timer.getName()).setLore(
                "§fCe timer fait partie du §amodule§f",
                "§f" + GameAPI.getModuleHandler().getCurrentModule().getName(),
                "",
                "§8▎ §fDurée : §a" + TimeUtil.niceTime(timer.getInitialDuration()),
                "",
                CC.CLICK_ME
        );
    }
}
