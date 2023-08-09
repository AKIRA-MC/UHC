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
public class EngineConfigurationEnchantments implements ConfigurationEnchantments {
    private int ironProtectionLimit = 3;
    private int diamondProtectionLimit = 2;
    private int ironSharpnessLimit = 4;
    private int diamondSharpnessLimit = 3;
    private int powerLimit = 3;
}
