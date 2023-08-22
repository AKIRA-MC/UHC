package fr.rhodless.uhc.module.power.defaults;


/**
 * Ce pouvoir s'active lorsque le joueur fait un clic gauche avec l'item
 */
public abstract class LeftClickPower extends ItemPower {
    public LeftClickPower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }
}
