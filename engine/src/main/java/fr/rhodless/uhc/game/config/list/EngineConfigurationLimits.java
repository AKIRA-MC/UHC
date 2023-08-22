package fr.rhodless.uhc.game.config.list;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EngineConfigurationLimits implements ConfigurationLimits {
    private int diamondLimit = 0;
    private int goldLimit = 0;
    private int ironLimit = 0;
}
