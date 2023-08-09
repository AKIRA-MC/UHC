package fr.rhodless.uhc.menu.host;

import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.game.scenario.configuration.ScenarioConfiguration;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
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
    private final Menu oldMenu;
    private final Scenario scenario;

    @Override
    public String getTitle(Player p0) {
        return "Configuration du scénario";
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player p0) {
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
        public ItemStack getItem(Player p0) {
            return configuration.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            configuration.onClick(new ScenarioConfigurationMenu(oldMenu, scenario), player);
        }
    }
}
