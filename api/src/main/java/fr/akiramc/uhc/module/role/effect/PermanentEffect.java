package fr.akiramc.uhc.module.role.effect;

import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class PermanentEffect {
    private final PotionEffectType type;
    private final int amplifier;

    public PermanentEffect(PotionEffectType type, int amplifier) {
        this.type = type;
        this.amplifier = amplifier;
    }

    public PermanentEffect(PotionEffectType type) {
        this(type, 0);
    }

    public PotionEffectType getType() {
        return type;
    }

    public int getAmplifier() {
        return amplifier;
    }

    public PotionEffect toPotionEffect() {
        return new PotionEffect(type, 7 * 20, amplifier, false, false);
    }
}
