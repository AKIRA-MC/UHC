package fr.rhodless.uhc.game.config.list;

import lombok.Getter;
import lombok.Setter;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
@Setter
public class EngineConfigurationTimers implements ConfigurationTimers {
    private int deconnexionTimer = 10 * 60;
    private int cycleTimer = 5 * 60;
    private int pvPTimer = 20 * 60;
    private int borderTimer = 90 * 60;
    private int rolesTimer = 20 * 60;
}
