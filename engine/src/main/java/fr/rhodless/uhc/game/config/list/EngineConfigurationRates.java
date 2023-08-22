package fr.rhodless.uhc.game.config.list;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EngineConfigurationRates implements ConfigurationRates {
    private int appleRate = 30;
    private int flintRate = 35;
    private int enderPearlRate = 33;
    private int experienceRate = 100;
}
