package fr.rhodless.uhc.module.power.defaults;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */

/**
 * Ce pouvoir s'active lorsque le joueur clique sur un joueur avec l'item
 */
public abstract class RightClickPlayerPower extends ClickPlayerPower {
    public RightClickPlayerPower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }
}
