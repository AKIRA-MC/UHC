package fr.rhodless.uhc.module.power.defaults;


/**
 * Ce pouvoir s'active lorsque le joueur clique sur un joueur avec l'item
 */
public abstract class LeftClickPlayerPower extends ClickPlayerPower {
    public LeftClickPlayerPower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }
}
