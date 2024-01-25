package fr.akiramc.uhc.game.configuration.list;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EngineConfigurationRules implements ConfigurationRules, Cloneable {
    private boolean diamondHelmet = true, diamondChestplate = true, diamondLeggings = true, diamondBoots = true,
            knockback = false, punch = false, fishingRod = false, lavaBucket = true, digDown = false, towers = false,
            potions = false, enderPearl = false, horses = false, flintAndSteel = true, flame = false;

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
