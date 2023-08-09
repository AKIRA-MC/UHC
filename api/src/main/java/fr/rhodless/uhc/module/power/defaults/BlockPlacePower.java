package fr.rhodless.uhc.module.power.defaults;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */

import org.bukkit.block.Block;

/**
 * Ce pouvoir s'active lorsque le joueur pose un bloc avec l'item
 */
public abstract class BlockPlacePower extends ItemPower {
    private Block block;

    public BlockPlacePower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }

    public Block getBlock() {
        return block;
    }

    public void setBlock(Block block) {
        this.block = block;
    }
}
