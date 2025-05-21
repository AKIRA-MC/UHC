package fr.akiramc.uhc.game.configuration.list;

import org.bukkit.potion.PotionType;

import java.util.Map;

public interface ConfigurationNether {
    boolean hasNether();

    void setNether(boolean nether);

    Map<PotionType, Boolean> getSplashPotions();

    Map<PotionType, Integer> getLevelPotions();

    boolean isSplashEnabled(PotionType potionType);

    void updatePotionLevel(PotionType potionType, int level);

    void updatePotionSplash(PotionType potionType, boolean splash);
}
