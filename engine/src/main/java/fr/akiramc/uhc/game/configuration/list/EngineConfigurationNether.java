package fr.akiramc.uhc.game.configuration.list;

import fr.akiramc.uhc.game.configuration.list.ConfigurationNether;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.potion.PotionType;

@Getter
@Setter
public class EngineConfigurationNether
        implements ConfigurationNether,
        Cloneable {
    private boolean nether = false;
    private Map<PotionType, Integer> levelPotions = new HashMap<PotionType, Integer>(){
        {
            this.put(PotionType.SPEED, 1);
            this.put(PotionType.FIRE_RESISTANCE, 1);
            this.put(PotionType.POISON, 0);
            this.put(PotionType.STRENGTH, 0);
            this.put(PotionType.REGEN, 1);
        }
    };
    private Map<PotionType, Boolean> splashPotions = new HashMap<PotionType, Boolean>(){
        {
            this.put(PotionType.SPEED, true);
            this.put(PotionType.FIRE_RESISTANCE, false);
            this.put(PotionType.POISON, false);
            this.put(PotionType.STRENGTH, false);
            this.put(PotionType.REGEN, true);
        }
    };

    public EngineConfigurationNether() {
    }

    public EngineConfigurationNether(EngineConfigurationNether other) {
        this.nether = other.nether;
        this.splashPotions = other.splashPotions;
        this.levelPotions = other.levelPotions;
    }

    public EngineConfigurationNether clone() {
        return new EngineConfigurationNether(this);
    }

    @Override
    public boolean hasNether() {
        return this.nether;
    }

    @Override
    public Map<PotionType, Boolean> getSplashPotions() {
        return Collections.unmodifiableMap(this.splashPotions);
    }

    @Override
    public Map<PotionType, Integer> getLevelPotions() {
        return Collections.unmodifiableMap(this.levelPotions);
    }

    @Override
    public boolean isSplashEnabled(PotionType effect) {
        if (!this.splashPotions.containsKey(effect)) {
            return false;
        }
        return this.splashPotions.get(effect);
    }

    @Override
    public void updatePotionLevel(PotionType potionType, int level) {
        int newLevel = this.levelPotions.get(potionType) + level;
        if (newLevel < 0) {
            newLevel = potionType.getMaxLevel();
        }
        if (newLevel > potionType.getMaxLevel()) {
            newLevel = 0;
        }
        this.levelPotions.put(potionType, newLevel);
    }

    @Override
    public void updatePotionSplash(PotionType potionType, boolean splash) {
        this.splashPotions.put(potionType, splash);
    }

}
