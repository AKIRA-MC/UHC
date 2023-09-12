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
public class EngineConfigurationEnchantments implements ConfigurationEnchantments, Cloneable {
    private int ironProtectionLimit = 3;
    private int diamondProtectionLimit = 2;
    private int ironSharpnessLimit = 3;
    private int diamondSharpnessLimit = 3;
    private int powerLimit = 3;

    // Constructeur de copie
    public EngineConfigurationEnchantments(EngineConfigurationEnchantments other) {
        this.ironProtectionLimit = other.ironProtectionLimit;
        this.diamondProtectionLimit = other.diamondProtectionLimit;
        this.ironSharpnessLimit = other.ironSharpnessLimit;
        this.diamondSharpnessLimit = other.diamondSharpnessLimit;
        this.powerLimit = other.powerLimit;
    }

    // Méthode pour cloner l'objet
    @Override
    public EngineConfigurationEnchantments clone() {
        return new EngineConfigurationEnchantments(this);
    }
}