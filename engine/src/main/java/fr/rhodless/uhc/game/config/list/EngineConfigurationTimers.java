package fr.rhodless.uhc.game.config.list;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EngineConfigurationTimers implements ConfigurationTimers {
    private int deconnexionTimer = 10 * 60;
    private int cycleTimer = 5 * 60;
    private int pvPTimer = 20 * 60;
    private int borderTimer = 90 * 60;
    private int rolesTimer = 20 * 60;
}
