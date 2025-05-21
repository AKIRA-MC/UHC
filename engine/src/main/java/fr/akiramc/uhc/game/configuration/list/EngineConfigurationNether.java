package fr.akiramc.uhc.game.configuration.list;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class EngineConfigurationNether implements ConfigurationNether, Cloneable {
    public static final Map<Material, PotionType> POTION_RECIPES = Map.ofEntries(
            Map.entry(Material.SUGAR, PotionType.SPEED),
            Map.entry(Material.MAGMA_CREAM, PotionType.FIRE_RESISTANCE),
            Map.entry(Material.SPIDER_EYE, PotionType.POISON),
            Map.entry(Material.BLAZE_POWDER, PotionType.STRENGTH),
            Map.entry(Material.GHAST_TEAR, PotionType.REGEN)
    );

    private boolean nether = false;

    private Map<PotionType, Integer> levelPotions = new HashMap<>() {{
        put(PotionType.SPEED, 1);
        put(PotionType.FIRE_RESISTANCE, 1);
        put(PotionType.POISON, 0);
        put(PotionType.STRENGTH, 0);
        put(PotionType.REGEN, 1);
    }};

    private Map<PotionType, Boolean> splashPotions = new HashMap<>() {{
        put(PotionType.SPEED, true);
        put(PotionType.FIRE_RESISTANCE, false);
        put(PotionType.POISON, false);
        put(PotionType.STRENGTH, false);
        put(PotionType.REGEN, true);
    }};

    public EngineConfigurationNether(EngineConfigurationNether other) {
        this.nether = other.nether;
        this.splashPotions = other.getSplashPotions();
        this.levelPotions = other.getLevelPotions();

    }

    @Override
    public EngineConfigurationNether clone() {
        return new EngineConfigurationNether(this);
    }

    @Override
    public boolean hasNether() {
        return nether;
    }

    @Override
    public Map<PotionType, Boolean> getSplashPotions() {
        return Collections.unmodifiableMap(splashPotions);
    }

    @Override
    public Map<PotionType, Integer> getLevelPotions() {
        return Collections.unmodifiableMap(levelPotions);
    }

    @Override
    public boolean isSplashEnabled(PotionType effect) {
        if (!splashPotions.containsKey(effect)) {
            return true;
        }

        return splashPotions.get(effect);
    }

    @Override
    public void updatePotionLevel(PotionType potionType, int level) {
        int newLevel = levelPotions.get(potionType) + level;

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
