package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public abstract class BlockPlacePower extends ItemPower {
    private Block block;

    public BlockPlacePower(GameProfile gameProfile, int cooldown, int maxUses) {
        super(gameProfile, cooldown, maxUses);
    }

    @Override
    public final boolean onEnable(Player player) {
        return this.onEnable(player, block);
    }

    public abstract boolean onEnable(Player player, Block block);

    public void setBlock(Block block) {
        this.block = block;
    }
}
