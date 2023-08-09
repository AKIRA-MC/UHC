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
public class EngineConfigurationLimits implements ConfigurationLimits {
    private int diamondLimit = 0;
    private int goldLimit = 0;
    private int ironLimit = 0;
}
