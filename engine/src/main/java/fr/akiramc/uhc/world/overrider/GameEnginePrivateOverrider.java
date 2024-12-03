package fr.akiramc.uhc.world.overrider;

import fr.akiramc.bukkit.overrider.PrivateOverrider;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

public class GameEnginePrivateOverrider implements PrivateOverrider {
    private final GameEngine gameEngine;
    private final EngineGameHandler gameHandler;

    public GameEnginePrivateOverrider(GameEngine gameEngine, EngineGameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;
    }

    @Override
    public boolean hasPermission(Player player) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player.getUniqueId());
        return gameProfile.hasHostAccess();
    }
}
