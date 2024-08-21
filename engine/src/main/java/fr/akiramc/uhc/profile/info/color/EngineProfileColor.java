package fr.akiramc.uhc.profile.info.color;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.GameProfile;

import java.util.HashMap;
import java.util.Map;

public class EngineProfileColor implements ProfileColor {
    private final GameEngine gameEngine;
    private final GameProfile gameProfile;

    private final Map<GameProfile, WrappedColor> profiles = new HashMap<>();

    public EngineProfileColor(GameEngine gameEngine, GameProfile gameProfile) {
        this.gameEngine = gameEngine;
        this.gameProfile = gameProfile;
    }

    @Override
    public WrappedColor getColor(GameProfile targetProfile) {
        return this.profiles.get(targetProfile);
    }

    @Override
    public void setColor(GameProfile targetProfile, WrappedColor color) {
        this.profiles.put(targetProfile, color);
    }
}
