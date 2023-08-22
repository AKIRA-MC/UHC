package fr.rhodless.uhc.game.config.list;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EngineConfigurationRules implements ConfigurationRules {
    private boolean diamondHelmet = true, diamondChestplate = true, diamondLeggings = true, diamondBoots = true;
    private boolean knockback = true, punch = false, fishingRod = false, lavaBucket = true;
    private boolean digDown = true, towers = true, potions = false, enderPearl = true;
    private boolean horses = false, flintAndSteel = true, flame = false;
}
