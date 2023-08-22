package fr.rhodless.uhc.module.power.defaults;


/**
 * Ce pouvoir s'active lorsque le joueur clique sur un joueur avec l'item
 */
public abstract class RightClickPlayerPower extends ClickPlayerPower {
    public RightClickPlayerPower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }
}
