package fr.akiramc.uhc.profile.info.fight;

import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.ProfileFight;
import fr.akiramc.uhc.profile.info.alert.ProfileAlert;
import fr.akiramc.uhc.profile.info.alert.impl.PlayerFightAlert;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class EngineProfileFight implements ProfileFight {
    private final static long FIGHT_DURATION = 20000;

    private final GameProfile gameProfile;

    private long lastFight = -1;

    @Override
    public boolean isFighting() {
        if (lastFight == -1) {
            return false;
        }

        return System.currentTimeMillis() - lastFight < FIGHT_DURATION;
    }

    @Override
    public void handleFight(GameProfile targetProfile) {
        ProfileFight targetFight = targetProfile.getFight();

        if (!isFighting() && !targetFight.isFighting()) {
            gameProfile.getAlert().handleAlert(PlayerFightAlert.class, false, targetProfile);
            targetProfile.getAlert().handleAlert(PlayerFightAlert.class, true, gameProfile);
        }

        lastFight = System.currentTimeMillis();
        targetFight.setLastFight(System.currentTimeMillis());
    }
}
