package fr.rhodless.uhc.game.config.list;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EngineConfigurationEnchantments implements ConfigurationEnchantments {
    private int ironProtectionLimit = 3;
    private int diamondProtectionLimit = 2;
    private int ironSharpnessLimit = 4;
    private int diamondSharpnessLimit = 3;
    private int powerLimit = 3;
}
