package fr.akiramc.uhc.game.timer;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.timer.impl.BorderTimer;
import fr.akiramc.uhc.game.timer.impl.InvincibilityTimer;
import fr.akiramc.uhc.game.timer.impl.PvPTimer;
import fr.akiramc.uhc.game.timer.impl.RoleTimer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.SneakyThrows;

@Getter
@RequiredArgsConstructor
public enum Timers {
    INVINCIBILITY(InvincibilityTimer.class),
    PVP(PvPTimer.class),
    BORDER(BorderTimer.class),
    ROLES(RoleTimer.class);

    private final Class<? extends CustomTimer> clazz;
    @Setter
    private CustomTimer customTimer;

    @SneakyThrows
    public static void handleStart(GameEngine gameEngine, GameHandler gameHandler) {
        for (Timers timers : values()) {
            timers.setCustomTimer(timers.getClazz().getConstructor(GameEngine.class, GameHandler.class)
                    .newInstance(gameEngine, gameHandler));
            timers.getCustomTimer().onStart();
        }
    }

    public boolean isLoading() {
        return customTimer == null || customTimer.getTimer() > 0;
    }
}
