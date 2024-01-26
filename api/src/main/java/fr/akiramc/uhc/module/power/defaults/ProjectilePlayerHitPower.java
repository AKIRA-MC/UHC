package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;

public abstract class ProjectilePlayerHitPower extends ItemPower {
    public ProjectilePlayerHitPower(GameProfile gameProfile, int cooldown, int maxUses) {
        super(gameProfile, cooldown, maxUses);
    }

    public abstract void onHit(Player player, Player target, Projectile projectile);

    public boolean isTargetCanBeNull(Player player) {
        return false;
    }
}
