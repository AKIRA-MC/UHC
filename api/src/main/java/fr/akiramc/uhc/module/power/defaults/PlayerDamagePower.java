package fr.akiramc.uhc.module.power.defaults;

import org.bukkit.entity.Player;

public abstract class PlayerDamagePower extends ItemPower {
    private Player target;

    public PlayerDamagePower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }

    @Override
    public boolean onEnable(Player player) {
        return this.onEnable(player, target);
    }

    public abstract boolean onEnable(Player player, Player target);

    public void setTarget(Player target) {
        this.target = target;
    }
}
