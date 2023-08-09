package fr.rhodless.uhc.game.scenario.configuration.timer;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.shared.util.TimeUtil;
import fr.rhodless.uhc.game.scenario.configuration.ScenarioConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

@Setter
@Getter
public abstract class TimerConfiguration extends ScenarioConfiguration {
    private int value;

    public TimerConfiguration(int defaultValue) {
        this.value = defaultValue;
    }

    @Override
    public String toString() {
        return TimeUtil.niceTime(value);
    }

    public abstract int minValue();

    public abstract int maxValue();

    public abstract TimerConfigurationType getType();

    public void onEnable() {

    }

    @Override
    public void onClick(Menu oldMenu, Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new TimerConfigurationMenu(oldMenu, this));
    }
}
