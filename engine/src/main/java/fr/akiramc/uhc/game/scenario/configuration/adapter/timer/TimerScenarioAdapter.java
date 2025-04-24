package fr.akiramc.uhc.game.scenario.configuration.adapter.timer;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.configuration.adapter.ScenarioAdapter;
import fr.akiramc.uhc.game.scenario.configuration.list.timer.TimerConfiguration;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class TimerScenarioAdapter implements ScenarioAdapter<TimerConfiguration> {
    private final GameEngine gameEngine;

    @Override
    public void onClick(Menu oldMenu, Player player, TimerConfiguration configuration) {
        BukkitAPI.getMenuHandler().openMenu(player, new TimerConfigurationMenu(gameEngine, oldMenu, configuration));
    }
}
