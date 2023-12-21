package fr.akiramc.uhc.module.power.defaults;

import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;

public abstract class ProjectilePlayerHitPower extends ItemPower {
    public ProjectilePlayerHitPower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }

    public abstract void onHit(Player player, Player target, Projectile projectile);

    public boolean shouldTargetCanBeNull(Player player) {
        return false;
    }
}
