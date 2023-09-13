package fr.akiramc.uhc.game.config.list;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.util.Vector;

@Getter
@Setter
@NoArgsConstructor
public class EngineConfigurationBorder implements ConfigurationBorder {
    private int initialBorder = 1250;
    private int finalBorder = 300;
    private double borderBlockPerSecond = 0.5;

    public EngineConfigurationBorder(EngineConfigurationBorder other) {
        this.initialBorder = other.initialBorder;
        this.finalBorder = other.finalBorder;
        this.borderBlockPerSecond = other.borderBlockPerSecond;
    }

    // Méthode pour cloner l'objet
    @Override
    public EngineConfigurationBorder clone() {
        return new EngineConfigurationBorder(this);
    }
}
