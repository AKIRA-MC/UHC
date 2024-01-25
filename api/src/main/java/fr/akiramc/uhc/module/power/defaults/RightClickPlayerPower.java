package fr.akiramc.uhc.module.power.defaults;

public abstract class RightClickPlayerPower extends ClickPlayerPower {
    public RightClickPlayerPower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }
}
