package fr.akiramc.uhc.game.scenario.configuration.number;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

@Setter
@Getter
public abstract class NumberConfiguration extends ScenarioConfiguration {
    protected final GameEngine gameEngine;

    private final String currency;
    private int value;

    public NumberConfiguration(GameEngine gameEngine, int defaultValue, String currency) {
        this.gameEngine = gameEngine;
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
        BukkitAPI.getMenuHandler().openMenu(player, new NumberConfigurationMenu(gameEngine, oldMenu, this));
    }
}
