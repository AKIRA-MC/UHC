package fr.akiramc.uhc.game.scenario.configuration.timer;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

@Setter
@Getter
public abstract class TimerConfiguration extends ScenarioConfiguration {
    private final GameEngine gameEngine;

    private int value;

    public TimerConfiguration(GameEngine gameEngine, int defaultValue) {
        this.gameEngine = gameEngine;

        this.value = defaultValue;
    }

    @Override
    public String toString() {
        return TimeUtil.niceTime(value);
    }

    public abstract int minValue();

    public abstract int maxValue();

    public abstract TimerConfigurationType getType();

    @Override
    public void onClick(Menu oldMenu, Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new TimerConfigurationMenu(gameEngine, oldMenu, this));
    }
}
