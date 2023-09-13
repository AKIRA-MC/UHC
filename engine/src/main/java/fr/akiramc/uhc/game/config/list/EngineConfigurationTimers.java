package fr.akiramc.uhc.game.config.list;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class EngineConfigurationTimers implements ConfigurationTimers, Cloneable {
    private int deconnexionTimer = 10 * 60;
    private int cycleTimer = 5 * 60;
    private int pvPTimer = 20 * 60;
    private int borderTimer = 90 * 60;
    private int rolesTimer = 20 * 60;

    // Constructeur de copie
    public EngineConfigurationTimers(EngineConfigurationTimers other) {
        this.deconnexionTimer = other.deconnexionTimer;
        this.cycleTimer = other.cycleTimer;
        this.pvPTimer = other.pvPTimer;
        this.borderTimer = other.borderTimer;
        this.rolesTimer = other.rolesTimer;
    }

    // Méthode pour cloner l'objet
    @Override
    public EngineConfigurationTimers clone() {
        return new EngineConfigurationTimers(this);
    }
}
