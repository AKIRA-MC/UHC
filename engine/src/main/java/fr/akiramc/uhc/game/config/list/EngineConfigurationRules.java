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
public class EngineConfigurationRules implements ConfigurationRules, Cloneable {
    private boolean diamondHelmet = true, diamondChestplate = true, diamondLeggings = true, diamondBoots = true;
    private boolean knockback = true, punch = false, fishingRod = false, lavaBucket = true;
    private boolean digDown = true, towers = true, potions = false, enderPearl = true;
    private boolean horses = false, flintAndSteel = true, flame = false;

    // Méthode pour cloner l'objet
    @Override
    public EngineConfigurationRules clone() {
        try {
            return (EngineConfigurationRules) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("La clonage de cette classe ne devrait pas échouer.", e);
        }
    }
}
