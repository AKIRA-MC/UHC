package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.uhc.profile.info.GameProfile;

/**
 * Ce pouvoir s'active lorsque le joueur clique sur un joueur avec l'item
 */
public abstract class LeftClickPlayerPower extends ClickPlayerPower {
    public LeftClickPlayerPower(GameProfile gameProfile, int cooldown, int maxUses) {
        super(gameProfile, cooldown, maxUses);
    }
}
