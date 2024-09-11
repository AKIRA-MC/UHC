package fr.akiramc.uhc.module.role.effect;

import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class PermanentEffect {
    private final PotionEffectType type;
    private final int amplifier;
    private final boolean onlyDay;
    private final boolean onlyNight;

    private boolean temporary = false;

    public PermanentEffect(PotionEffectType type, int amplifier) {
        this.type = type;
        this.amplifier = amplifier;
        this.onlyDay = false;
        this.onlyNight = false;
    }

    public PermanentEffect(PotionEffectType type, int amplifier, boolean onlyDay, boolean onlyNight) {
        this.type = type;
        this.amplifier = amplifier;
        this.onlyDay = onlyDay;
        this.onlyNight = onlyNight;
    }

    public PermanentEffect(PotionEffectType type, int amplifier, boolean temporary) {
        this.type = type;
        this.amplifier = amplifier;
        this.onlyDay = false;
        this.onlyNight = false;
        this.temporary = temporary;
    }

    public PermanentEffect(PotionEffectType type, int amplifier, boolean onlyDay, boolean onlyNight, boolean temporary) {
        this.type = type;
        this.amplifier = amplifier;
        this.onlyDay = onlyDay;
        this.onlyNight = onlyNight;
        this.temporary = temporary;
    }

    public PermanentEffect(PotionEffectType type) {
        this(type, 0);
    }

    public boolean isOnlyDay() {
        return onlyDay;
    }

    public boolean isOnlyNight() {
        return onlyNight;
    }

    public PotionEffectType getType() {
        return type;
    }

    public int getAmplifier() {
        return amplifier;
    }

    public PotionEffect toPotionEffect() {
        return new PotionEffect(type, Integer.MAX_VALUE, amplifier, false, false);
    }

    public boolean isTemporary() {
        return temporary;
    }

    @Override
    public PermanentEffect clone() {
        return new PermanentEffect(type, amplifier, onlyDay, onlyNight);
    }
}
