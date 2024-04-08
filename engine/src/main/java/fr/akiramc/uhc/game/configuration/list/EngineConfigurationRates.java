package fr.akiramc.uhc.game.configuration.list;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EngineConfigurationRates implements ConfigurationRates, Cloneable {
    private int appleRate = 30;
    private int flintRate = 35;
    private int enderPearlRate = 33;
    private int experienceRate = 100;

    // Constructeur de copie
    public EngineConfigurationRates(EngineConfigurationRates other) {
        this.appleRate = other.appleRate;
        this.flintRate = other.flintRate;
        this.enderPearlRate = other.enderPearlRate;
        this.experienceRate = other.experienceRate;
    }

    // Méthode pour cloner l'objet
    @Override
    public EngineConfigurationRates clone() {
        return new EngineConfigurationRates(this);
    }
}
