package fr.akiramc.uhc.game.scenario.configuration.floatant;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

@Setter
@Getter
public abstract class FloatConfiguration extends ScenarioConfiguration {
    private final String currency;
    private float value;

    public FloatConfiguration(float defaultValue, String currency) {
        this.value = defaultValue;
        this.currency = currency;
    }

    @Override
    public String toString() {
        return value + currency;
    }

    public abstract float minValue();

    public abstract float maxValue();

    public abstract FloatConfigurationType getType();

    @Override
    public void onClick(Menu oldMenu, Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new FloatConfigurationMenu(oldMenu, this));
    }
}
