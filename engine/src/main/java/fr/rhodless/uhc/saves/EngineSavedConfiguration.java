package fr.rhodless.uhc.saves;

import com.google.gson.annotations.SerializedName;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.config.EngineGameConfiguration;
import fr.rhodless.uhc.game.config.GameConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;

import java.util.UUID;

@Getter
@Setter
public class EngineSavedConfiguration implements SavedConfiguration {

    @SerializedName("_id")
    private final String id = UUID.randomUUID().toString();

    private final UUID authorId;

    private String name = GameAPI.getGameHandler().getGameConfiguration().getName();

    private String module;

    private boolean publicConfiguration = false;

    private long createdAt = System.currentTimeMillis();

    private long lastUpdate = System.currentTimeMillis();

    private Material icon = Material.AIR;

    private EngineGameConfiguration gameConfiguration;

    public EngineSavedConfiguration(UUID authorId, EngineGameConfiguration gameConfiguration) {
        this.authorId = authorId;
        this.gameConfiguration = gameConfiguration;
        this.module = GameEngine.getInstance().getModuleHandler().getCurrentModule().getName();
    }

    @Override
    public void setGameConfiguration(GameConfiguration gameConfiguration) {
        this.gameConfiguration = (EngineGameConfiguration) gameConfiguration;
    }
}
