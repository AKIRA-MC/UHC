package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

public abstract class EmptyPower extends ItemPower {
    public EmptyPower(GameProfile gameProfile) {
        super(gameProfile, -1, -1);
    }

    @Override
    public boolean onEnable(Player player) {
        return false;
    }

    @Override
    public boolean isGive() {
        return false;
    }
}
