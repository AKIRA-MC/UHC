package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.uhc.log.AbstractLog;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

public abstract class ClickPlayerPower extends ItemPower {
    private Player target;

    public ClickPlayerPower(GameProfile gameProfile, int cooldown, int maxUses) {
        super(gameProfile, cooldown, maxUses);
    }


    @Override
    public final boolean onEnable(Player player) {
        return this.onEnable(player, target);
    }

    public abstract boolean onEnable(Player player, Player target);

    public abstract int getDistance();

    public Player getTarget() {
        return target;
    }

    public void setTarget(Player target) {
        this.target = target;
    }

    public boolean isSendMissMessage() {
        return true;
    }
}
