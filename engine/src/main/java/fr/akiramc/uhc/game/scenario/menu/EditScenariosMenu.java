package fr.akiramc.uhc.game.scenario.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.game.scenario.ScenarioHandler;
import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.adapter.ScenarioAdapter;
import fr.akiramc.uhc.game.state.GameState;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class EditScenariosMenu extends PaginatedMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Scénarios";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (Scenario scenario : gameEngine.getGameHandler().getScenarioHandler().getScenarios()) {
            buttons.put(buttons.size(), new ScenarioButton(scenario));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private class ScenarioButton extends Button {
        private final Scenario scenario;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            ScenarioHandler scenarioHandler = gameEngine.getGameHandler().getScenarioHandler();
            lore.add("§7Ce scénario est " + (scenarioHandler.getEnabledScenarios().contains(scenario) ?
                    "§aactivé" : "§cdésactivé") + " §7et");

            lore.add("§7fait partie de la configuration");
            lore.add("§e" + scenario.getCategory().getName() + "§7.");
            lore.add(" ");
            lore.add("§6┃ §f§lDescription:");
            for (String s : scenario.getDescription()) {
                lore.add(" §8▪ §7" + s);
            }
            if (!scenario.getConfigurations().isEmpty()) {
                lore.add(" ");
                lore.add("§6┃ §f§lConfiguration:");
                for (ScenarioConfiguration configuration : scenario.getConfigurations()) {
                    lore.add(" §6▪ §f" + configuration.getName() + ": " + configuration.getColor() + configuration);
                }
            }

            List<Scenario> incompatibleScenarios = scenarioHandler.getEnabledScenarios()
                    .stream()
                    .filter(s -> scenario.getIncompatibleScenarios().contains(s.getClass()))
                    .filter(s -> !s.equals(scenario))
                    .toList();

            if (!incompatibleScenarios.isEmpty()) {
                lore.add(" ");
                lore.add("§6┃ §f§lIncompatibilités:");
                for (Scenario s : incompatibleScenarios) {
                    lore.add(" §8▪ §c" + s.getName());
                }
            }

            lore.add(" ");
            lore.add("§6§l» §eCliquez-ici pour " + (scenarioHandler.getEnabledScenarios().contains(scenario) ?
                    "le désactiver" : "l'activer"));
            if (!scenario.getConfigurations().isEmpty()) {
                lore.add("§6§l» §eClique-droit pour le configurer");
            }

            ItemBuilder builder = new ItemBuilder(scenario.getIcon())
                    .setAmount(scenarioHandler.getEnabledScenarios().contains(scenario) ? 1 : 0)
                    .setName("§6§l" + scenario.getName())
                    .hideItemFlags()
                    .setLore(lore);
            if (scenarioHandler.getEnabledScenarios().contains(scenario)) {
                builder.addEnchant(Enchantment.DURABILITY, 1);
            }

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            ScenarioHandler scenarioHandler = gameEngine.getGameHandler().getScenarioHandler();

            if (clickType.name().contains("LEFT")) {
                if (scenarioHandler.getEnabledScenarios().contains(scenario)) {
                    if (gameEngine.getGameHandler().getGameState() == GameState.PLAYING) {
                        player.sendMessage(CC.prefix("§cTu ne peux pas désactiver un scénario en jeu.", CC.UHC_PREFIX));
                        return;
                    }

                    scenarioHandler.removeEnabledScenario(scenario);
                } else {
                    List<Scenario> incompatibleScenarios = scenarioHandler.getEnabledScenarios()
                            .stream()
                            .filter(s -> scenario.getIncompatibleScenarios().contains(s.getClass()))
                            .filter(s -> !s.equals(scenario))
                            .toList();

                    if (!incompatibleScenarios.isEmpty()) {
                        Button.playFail(player);
                        return;
                    }

                    scenarioHandler.addEnabledScenario(scenario);

                    if (gameEngine.getGameHandler().getGameState() == GameState.PLAYING) {
                        scenario.onPreStart();
                        scenario.onGameStart();
                        Bukkit.getPluginManager().registerEvents(scenario, gameEngine.getPlugin());
                    }
                }
            }

            if (clickType.name().contains("RIGHT")) {
                if (scenario.getConfigurations().isEmpty()) {
                    player.sendMessage(CC.prefix("§cCe scénario n'est pas configurable.", CC.UHC_PREFIX));
                    return;
                }

                if (scenario.getConfigurations().size() == 1) {
                    ScenarioConfiguration config = scenario.getConfigurations().get(0);
                    ScenarioAdapter<ScenarioConfiguration> adapter = scenarioHandler.getAdapter(config.getClass());
                    adapter.onClick(EditScenariosMenu.this, player, config);
                } else {
                    BukkitAPI.getMenuHandler().openMenu(player, new ScenarioConfigurationMenu(gameEngine, EditScenariosMenu.this, scenario));
                }
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return clickType.name().contains("LEFT");
        }
    }
}
