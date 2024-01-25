package fr.akiramc.uhc.game.configuration.list;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EngineConfigurationLimits implements ConfigurationLimits, Cloneable {
    private int diamondLimit = 0;
    private int goldLimit = 0;
    private int ironLimit = 0;

    // Constructeur de copie
    public EngineConfigurationLimits(EngineConfigurationLimits other) {
        this.diamondLimit = other.diamondLimit;
        this.goldLimit = other.goldLimit;
        this.ironLimit = other.ironLimit;
    }

    // Méthode pour cloner l'objet
    @Override
    public EngineConfigurationLimits clone() {
        return new EngineConfigurationLimits(this);
    }
}
