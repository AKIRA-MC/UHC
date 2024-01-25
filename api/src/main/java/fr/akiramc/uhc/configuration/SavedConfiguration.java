package fr.akiramc.uhc.configuration;

import fr.akiramc.uhc.game.configuration.GameConfiguration;
import org.bukkit.Material;

import java.util.UUID;

public interface SavedConfiguration {

    String getId();

    UUID getAuthorId();

    String getName();

    void setName(String name);

    String getModule();

    Material getIcon();

    void setIcon(Material icon);

    boolean isPublicConfiguration();

    void setPublicConfiguration(boolean publicConfiguration);

    long getCreatedAt();

    long getLastUpdate();

    void setLastUpdate(long lastUpdate);

    GameConfiguration getGameConfiguration();

    void setGameConfiguration(GameConfiguration gameConfiguration);

}
