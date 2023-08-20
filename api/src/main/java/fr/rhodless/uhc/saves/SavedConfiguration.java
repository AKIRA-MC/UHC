package fr.rhodless.uhc.saves;

import fr.rhodless.uhc.game.config.GameConfiguration;

import java.util.UUID;

public interface SavedConfiguration {

    String getId();

    UUID getAuthorId();

    String getName();

    void setName(String name);

    String getModule();

    boolean isPublicConfiguration();

    void setPublicConfiguration(boolean publicConfiguration);

    long getCreatedAt();

    long getLastUpdate();

    void setLastUpdate(long lastUpdate);

    GameConfiguration getGameConfiguration();

    void setGameConfiguration(GameConfiguration gameConfiguration);

}
