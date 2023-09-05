package fr.akiramc.uhc.module.power.defaults;

import org.bukkit.entity.Player;

public abstract class EmptyPower extends ItemPower {
    public EmptyPower(String... metadata) {
        super(-1, -1, metadata);
    }

    @Override
    public boolean onEnable(Player player) {
        return false;
    }

    @Override
    public boolean shouldGiveAtDistribution() {
        return false;
    }
}
