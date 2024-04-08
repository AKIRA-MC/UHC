package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

public abstract class PlayerDamagePower extends ItemPower {
    private Player target;

    public PlayerDamagePower(GameProfile gameProfile, int cooldown, int maxUses) {
        super(gameProfile, cooldown, maxUses);
    }

    @Override
    public final boolean onEnable(Player player) {
        return this.onEnable(player, target);
    }

    public abstract boolean onEnable(Player player, Player target);

    public void setTarget(Player target) {
        this.target = target;
    }
}
