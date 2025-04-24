package fr.akiramc.uhc.game.scenario.configuration.adapter.floatant;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.configuration.adapter.ScenarioAdapter;
import fr.akiramc.uhc.game.scenario.configuration.list.floatant.FloatConfiguration;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class FloatScenarioAdapter implements ScenarioAdapter<FloatConfiguration> {
    private final GameEngine gameEngine;

    @Override
    public void onClick(Menu oldMenu, Player player, FloatConfiguration configuration) {
        BukkitAPI.getMenuHandler().openMenu(player, new FloatConfigurationMenu(gameEngine, oldMenu, configuration));
    }
}
