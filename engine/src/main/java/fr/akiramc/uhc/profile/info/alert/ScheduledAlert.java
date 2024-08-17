package fr.akiramc.uhc.profile.info.alert;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;

@Getter
@Setter
public abstract class ScheduledAlert extends EngineAlert {
    protected long expiredTime = -1;

    public ScheduledAlert(GameEngine gameEngine, String name, ItemStack icon, long time) {
        super(gameEngine, name, icon, time);
    }

    @Override
    public boolean isActive() {
        if (expiredTime == -1) {
            return false;
        }

        return gameEngine.getGameHandler().getDuration() < expiredTime;
    }

    public void onEnd(GameProfile gameProfile) {
    }
}
