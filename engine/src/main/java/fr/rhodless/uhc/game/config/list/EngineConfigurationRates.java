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
public class EngineConfigurationRates implements ConfigurationRates {
    private int appleRate = 30;
    private int flintRate = 35;
    private int enderPearlRate = 33;
    private int experienceRate = 100;
}
