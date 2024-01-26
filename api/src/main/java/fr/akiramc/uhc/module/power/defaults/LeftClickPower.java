package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.uhc.profile.info.GameProfile;

/**
 * Ce pouvoir s'active lorsque le joueur fait un clic gauche avec l'item
 */
public abstract class LeftClickPower extends ItemPower {
    public LeftClickPower(GameProfile gameProfile, int cooldown, int maxUses) {
        super(gameProfile, cooldown, maxUses);
    }
}
