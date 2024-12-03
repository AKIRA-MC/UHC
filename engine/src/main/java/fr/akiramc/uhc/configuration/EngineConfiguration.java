package fr.akiramc.uhc.configuration;

import com.google.gson.annotations.SerializedName;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.EngineGameConfiguration;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;

import java.util.UUID;

@Getter
@Setter
public class EngineConfiguration implements Configuration {
    @SerializedName("_id")
    private final String id = UUID.randomUUID().toString();

    private final UUID authorId;

    private String name;

    private String module;

    private boolean publicConfiguration = false;

    private long createdAt = System.currentTimeMillis();

    private long lastUpdate = System.currentTimeMillis();

    private Material icon = Material.AIR;

    private EngineGameConfiguration gameConfiguration;

    public EngineConfiguration(GameEngine gameEngine, UUID authorId, EngineGameConfiguration gameConfiguration) {
        this.authorId = authorId;
        this.gameConfiguration = gameConfiguration;
        this.module = gameEngine.getModuleHandler().getCurrentModule().getModeId();
        this.name = gameEngine.getGameHandler().getGameConfiguration().getName();
    }

    // default constructor for mongo
    public EngineConfiguration(UUID authorId) {
        this.authorId = authorId;
    }

    @Override
    public void setGameConfiguration(GameConfiguration gameConfiguration) {
        this.gameConfiguration = (EngineGameConfiguration) gameConfiguration;
    }
}
