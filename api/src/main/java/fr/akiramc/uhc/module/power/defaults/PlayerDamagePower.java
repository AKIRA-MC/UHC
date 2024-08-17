package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

public abstract class PlayerDamagePower extends ItemPower {
    private Player target;
    private boolean cancelled;

    public PlayerDamagePower(GameProfile gameProfile, int cooldown, int maxUses) {
        super(gameProfile, cooldown, maxUses);
    }

    @Override
    public final boolean onEnable(Player player) {
        return this.onEnable(player, target, cancelled);
    }

    public abstract boolean onEnable(Player player, Player target, boolean cancelled);

    public void setTarget(Player target) {
        this.target = target;
    }

    public Player getTarget() {
        return target;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
