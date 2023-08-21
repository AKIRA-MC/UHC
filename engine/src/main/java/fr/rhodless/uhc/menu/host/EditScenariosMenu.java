package fr.rhodless.uhc.menu.host;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.game.scenario.ScenarioHandler;
import fr.rhodless.uhc.game.scenario.configuration.ScenarioConfiguration;
import fr.rhodless.uhc.game.state.GameState;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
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
public class EditScenariosMenu extends PaginatedMenu {
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Scénarios";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (Scenario scenario : GameEngine.getInstance().getGameHandler().getScenarioHandler().getScenarios()) {
            buttons.put(buttons.size(), new ScenarioButton(scenario));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class ScenarioButton extends Button {
        private final Scenario scenario;

        @Override
        public ItemStack getItem(Player p0) {
            List<String> lore = new ArrayList<>();
            lore.add("§fCe scénario est " + (GameAPI.getGameHandler().getScenarioHandler().getEnabledScenarios().contains(scenario) ? "§aactivé" : "§cdésactivé") + " §fet fait partie");
            lore.add("§fde la catégorie " + GameAPI.getModuleHandler().getCurrentModule().getMainColor() + scenario.getCategory().getName() + "§f.");
            lore.add(" ");
            lore.add("§8Description :");
            for (String s : scenario.getDescription()) {
                lore.add("§8▎ §f" + s);
            }
            if (!scenario.getConfigurations().isEmpty()) {
                lore.add(" ");
                lore.add("§8Configuration :");
                for (ScenarioConfiguration configuration : scenario.getConfigurations()) {
                    lore.add("§8▎ §f" + configuration.getName() + " : " + configuration.getColor() + configuration);
                }
            }
            lore.add(" ");
            lore.add("§6§l» §eCliquez-ici pour " + (GameAPI.getGameHandler().getScenarioHandler().getEnabledScenarios().contains(scenario) ? "le désactiver" : "l'activer"));
            if (!scenario.getConfigurations().isEmpty()) {
                lore.add("§6§l» §eClique-droit pour le configurer");
            }

            ItemBuilder builder = new ItemBuilder(scenario.getIcon())
                    .setAmount(GameAPI.getGameHandler().getScenarioHandler().getEnabledScenarios().contains(scenario) ? 1 : 0)
                    .setName("§e§l" + scenario.getName())
                    .setLore(lore);
            if (GameAPI.getGameHandler().getScenarioHandler().getEnabledScenarios().contains(scenario)) {
                builder.addEnchant(Enchantment.DURABILITY, 1);
                builder.hideItemFlags();
            }

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            ScenarioHandler scenarioHandler = GameAPI.getGameHandler().getScenarioHandler();

            if (clickType.name().contains("LEFT")) {
                if (GameAPI.getGameHandler().getScenarioHandler().getEnabledScenarios().contains(scenario)) {
                    if (GameAPI.getGameHandler().getGameState() == GameState.PLAYING) {
                        player.sendMessage(CC.error("Vous ne pouvez pas désactiver un scénario en cours de partie."));
                        return;
                    }

                    GameAPI.getGameHandler().getScenarioHandler().getEnabledScenarios().remove(scenario);
                } else {
                    GameAPI.getGameHandler().getScenarioHandler().getEnabledScenarios().add(scenario);

                    if (GameAPI.getGameHandler().getGameState() == GameState.PLAYING) {
                        Bukkit.getPluginManager().registerEvents(scenario, GameAPI.getPlugin());
                    }
                }
            }

            if (clickType.name().contains("RIGHT")) {
                if (scenario.getConfigurations().isEmpty()) {
                    player.sendMessage(CC.error("Ce scénario n'est pas configurable."));
                    return;
                }

                if (scenario.getConfigurations().size() == 1) {
                    scenario.getConfigurations().get(0).onClick(new EditScenariosMenu(oldMenu), player);
                } else {
                    BukkitAPI.getMenuHandler().openMenu(player, new ScenarioConfigurationMenu(new EditScenariosMenu(oldMenu), scenario));
                }
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return clickType.name().contains("LEFT");
        }
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }
}
