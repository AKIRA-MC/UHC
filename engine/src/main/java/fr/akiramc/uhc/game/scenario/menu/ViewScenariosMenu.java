package fr.akiramc.uhc.game.scenario.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.Scenario;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class ViewScenariosMenu extends PaginatedMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Scénarios";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (Scenario enabledScenario : gameEngine.getGameHandler().getScenarioHandler().getEnabledScenarios()) {
            buttons.put(buttons.size(), new ScenarioButton(enabledScenario));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class ScenarioButton extends Button {
        private final Scenario enabledScenario;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            lore.add("§7Ce scénario est §aactivé");
            lore.add("§7et fait partie de la");
            lore.add("§7catégorie §e" + enabledScenario.getCategory().getName() + "§7.");
            lore.add(" ");
            lore.add("§6┃ §f§lDescription:");
            for (String s : enabledScenario.getDescription()) {
                lore.add(" §8▪ §7" + s);
            }
            lore.add(" ");
            lore.add("§6§l» §7Scénario " + (enabledScenario.isEnabledAfterPvP() ? "§aactivé" : "§cdésactivé") + " §7après le PvP");

            return new ItemBuilder(enabledScenario.getIcon()).setName("§6§l" + enabledScenario.getName())
                    .setLore(lore).toItemStack();
        }
    }
}
