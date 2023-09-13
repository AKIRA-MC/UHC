package fr.akiramc.uhc.game.scenario.configuration.timer;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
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
