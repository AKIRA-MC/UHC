package fr.rhodless.uhc.game.scenario.configuration.number;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.uhc.game.scenario.configuration.ScenarioConfiguration;
import fr.rhodless.bukkit.menu.Menu;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

@Setter
@Getter
public abstract class NumberConfiguration extends ScenarioConfiguration {
    private int value;
    private final String currency;

    public NumberConfiguration(int defaultValue, String currency) {
        this.value = defaultValue;
        this.currency = currency;
    }

    @Override
    public String toString() {
        return value + currency;
    }

    public abstract int minValue();

    public abstract int maxValue();

    public abstract NumberConfigurationType getType();

    @Override
    public void onClick(Menu oldMenu, Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new NumberConfigurationMenu(oldMenu, this));
    }
}
