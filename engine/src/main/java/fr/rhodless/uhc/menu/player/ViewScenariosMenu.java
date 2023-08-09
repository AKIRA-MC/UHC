package fr.rhodless.uhc.menu.player;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.scenario.Scenario;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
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
public class ViewScenariosMenu extends PaginatedMenu {
    private final Menu oldMenu;

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Scénarios";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (Scenario enabledScenario : GameEngine.getInstance().getGameHandler().getScenarioHandler().getEnabledScenarios()) {
            buttons.put(buttons.size(), new ScenarioButton(enabledScenario));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private static class ScenarioButton extends Button {
        private final Scenario enabledScenario;

        @Override
        public ItemStack getItem(Player p0) {
            List<String> lore = new ArrayList<>();
            lore.add("§fCe scénario est §aactivé §fet fait partie");
            lore.add("§fde la catégorie §e" + enabledScenario.getCategory().getName() + "§f.");
            lore.add(" ");
            lore.add("§8Description :");
            for (String s : enabledScenario.getDescription()) {
                lore.add("§8▎ §f" + s);
            }
            lore.add(" ");
            lore.add("§6§l» §fScénario " + (enabledScenario.isEnabledAfterPvP() ? "§aactivé" : "§cdésactivé") + " §faprès le PvP");

            return new ItemBuilder(enabledScenario.getIcon()).setName("§e§l" + enabledScenario.getName())
                    .setLore(lore).toItemStack();
        }
    }
}
