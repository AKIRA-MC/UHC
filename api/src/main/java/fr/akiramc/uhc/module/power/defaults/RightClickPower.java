package fr.akiramc.uhc.module.power.defaults;

public abstract class RightClickPower extends ItemPower {
    public RightClickPower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }
}
