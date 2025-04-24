package fr.akiramc.uhc.game.scenario.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.game.scenario.ScenarioHandler;
import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.adapter.ScenarioAdapter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@Getter
@RequiredArgsConstructor
public class ScenarioConfigurationMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;
    private final Scenario scenario;

    @Override
    public String getTitle(Player player) {
        return "Configuration du scénario";
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int i = 10;
        for (ScenarioConfiguration configuration : scenario.getConfigurations()) {
            buttons.put(i++, new ScenarioConfigurationButton(configuration));
        }

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return 7;
    }

    @RequiredArgsConstructor
    private class ScenarioConfigurationButton extends Button {
        private final ScenarioConfiguration configuration;

        @Override
        public ItemStack getItem(Player player) {
            return configuration.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            ScenarioHandler scenarioHandler = gameEngine.getGameHandler().getScenarioHandler();

            ScenarioAdapter<ScenarioConfiguration> adapter = scenarioHandler.getAdapter(configuration.getClass());
            adapter.onClick(ScenarioConfigurationMenu.this, player, configuration);
        }
    }
}
