package fr.akiramc.uhc.game.scenario.configuration.adapter.number;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.configuration.adapter.ScenarioAdapter;
import fr.akiramc.uhc.game.scenario.configuration.list.number.NumberConfiguration;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class NumberScenarioAdapter implements ScenarioAdapter<NumberConfiguration> {
    private final GameEngine gameEngine;

    @Override
    public void onClick(Menu oldMenu, Player player, NumberConfiguration configuration) {
        BukkitAPI.getMenuHandler().openMenu(player, new NumberConfigurationMenu(gameEngine, oldMenu, configuration));
    }
}
