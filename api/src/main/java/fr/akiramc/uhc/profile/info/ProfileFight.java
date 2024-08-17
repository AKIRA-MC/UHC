package fr.akiramc.uhc.profile.info;

public interface ProfileFight {
    long getLastFight();

    void setLastFight(long lastFight);

    boolean isFighting();

    void handleFight(GameProfile targetProfile);
}
