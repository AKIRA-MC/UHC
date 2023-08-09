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
public class EngineConfigurationRules implements ConfigurationRules {
    private boolean diamondHelmet = true, diamondChestplate = true, diamondLeggings = true, diamondBoots = true;
    private boolean knockback = true, punch = false, fishingRod = false, lavaBucket = true;
    private boolean digDown = true, towers = true, potions = false, enderPearl = true;
    private boolean horses = false, flintAndSteel = true, flame = false;
}
