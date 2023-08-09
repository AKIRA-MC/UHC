package fr.rhodless.uhc.menu.host.module.roles;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.module.camp.Camp;
import fr.rhodless.uhc.module.role.QuickRoleInfo;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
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
public class EditRolesCamp extends PaginatedMenu {
    private final List<Camp> camp;
    private final Menu oldMenu;

    public EditRolesCamp(Camp camp, Menu oldMenu) {
        this.camp = Collections.singletonList(camp);
        this.oldMenu = oldMenu;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player p0) {
        if (camp.size() == 1) return "Rôles du camp " + camp.get(0).getName();
        else return "Rôles des camps";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (QuickRoleInfo role : GameAPI.getModuleHandler().getCurrentModule().getRoles()) {
            if (camp.contains(role.getCamp())) {
                buttons.put(buttons.size(), new EditRoleButton(role));
            }
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private static class EditRoleButton extends Button {
        private final QuickRoleInfo role;

        @Override
        public ItemStack getItem(Player p0) {
            int count = GameAPI.getGameHandler().getGameConfiguration().getEnabledRolesCount(role);
            return new ItemBuilder(role.getDisplay()).setAmount(count)
                    .setName(role.getCamp().getColor() + role.getName()).setLore(
                            "§fPermet d'§aajouter §fou de §cretirer§fun",
                            "§frôle pour la partie.",
                            "",
                            "§8▎ §fNombre : §a" + count,
                            "",
                            "§6§l» §eClic gauche pour ajouter",
                            "§6§l» §eClic droit pour retirer"
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (clickType == ClickType.LEFT) {
                GameAPI.getGameHandler().getGameConfiguration().getEnabledRoles().add(role);
            } else if (clickType == ClickType.RIGHT) {
                GameAPI.getGameHandler().getGameConfiguration().getEnabledRoles().remove(role);
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
