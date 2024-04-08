package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.uhc.profile.info.GameProfile;

public abstract class LeftClickPlayerPower extends ClickPlayerPower {
    public LeftClickPlayerPower(GameProfile gameProfile, int cooldown, int maxUses) {
        super(gameProfile, cooldown, maxUses);
    }
}
