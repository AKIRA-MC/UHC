package fr.rhodless.uhc.menu.host.module.camps;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.menu.host.module.ModuleMenu;
import fr.rhodless.uhc.module.Module;
import fr.rhodless.uhc.module.camp.Camp;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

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
public class ViewOtherCampsMenu extends PaginatedMenu {
    private final Menu oldMenu;

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Autres Camps";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        Module module = GameAPI.getModuleHandler().getCurrentModule();
        for (Camp camp : module.getCamps()) {
            if (camp.equals(module.getHeroesCamp()) || camp.equals(module.getVillainsCamp())) {
                continue;
            }

            buttons.put(buttons.size(), new ModuleMenu.ViewCampButton(new ViewOtherCampsMenu(oldMenu), camp));
        }

        return buttons;
    }
}
