package fr.rhodless.uhc.game.config.list;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EngineConfigurationBorder implements ConfigurationBorder {
    private int initialBorder = 1250;
    private int finalBorder = 300;
    private double borderBlockPerSecond = 0.5;
}
