package fr.rhodless.uhc.module.power.defaults;


/**
 * Ce pouvoir s'active lorsque le joueur fait un clic droit avec l'item
 */
public abstract class RightClickPower extends ItemPower {
    public RightClickPower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }
}
