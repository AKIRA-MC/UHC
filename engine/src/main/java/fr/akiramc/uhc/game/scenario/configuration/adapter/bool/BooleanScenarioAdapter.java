package fr.akiramc.uhc.game.scenario.configuration.adapter.bool;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.configuration.adapter.ScenarioAdapter;
import fr.akiramc.uhc.game.scenario.configuration.list.bool.BooleanConfiguration;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class BooleanScenarioAdapter implements ScenarioAdapter<BooleanConfiguration> {
    private final GameEngine gameEngine;

    @Override
    public void onClick(Menu oldMenu, Player player, BooleanConfiguration configuration) {
        configuration.setValue(!configuration.getValue());
    }

    @Override
    public boolean updateOnClick() {
        return true;
    }
}