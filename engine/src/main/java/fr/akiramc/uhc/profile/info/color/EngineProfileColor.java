package fr.akiramc.uhc.profile.info.color;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class EngineProfileColor implements ProfileColor {
    private final GameEngine gameEngine;
    private final GameProfile gameProfile;

    private final Map<GameProfile, Camp> profiles = new HashMap<>();

    public EngineProfileColor(GameEngine gameEngine, GameProfile gameProfile) {
        this.gameEngine = gameEngine;
        this.gameProfile = gameProfile;
    }

    @Override
    public Camp getColor(GameProfile targetProfile) {
        return this.profiles.get(targetProfile);
    }

    @Override
    public void setColor(GameProfile targetProfile, Camp camp) {
        this.profiles.put(targetProfile, camp);
    }

    @Override
    public boolean isSameColor(Player target) {
        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
        return isSameColor(targetProfile);
    }

    @Override
    public boolean isSameColor(GameProfile targetProfile) {
        Camp targetCamp = this.profiles.get(targetProfile);
        Camp camp = this.gameProfile.getCamp();
        return targetCamp != null && targetCamp.equals(camp);
    }
}
