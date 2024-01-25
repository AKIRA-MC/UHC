package fr.akiramc.uhc.module.power.defaults;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public abstract class BlockPlacePower extends ItemPower {
    private Block block;

    public BlockPlacePower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }

    @Override
    public boolean onEnable(Player player) {
        return this.onEnable(player, block);
    }

    public abstract boolean onEnable(Player player, Block block);

    public void setBlock(Block block) {
        this.block = block;
    }
}
