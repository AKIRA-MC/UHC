package fr.rhodless.uhc.module.power.defaults;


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
