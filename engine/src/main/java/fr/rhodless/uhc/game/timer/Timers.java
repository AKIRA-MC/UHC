package fr.rhodless.uhc.game.timer;

import fr.rhodless.uhc.game.timer.impl.BorderTimer;
import fr.rhodless.uhc.game.timer.impl.InvincibilityTimer;
import fr.rhodless.uhc.game.timer.impl.PvPTimer;
import fr.rhodless.uhc.game.timer.impl.RoleTimer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
@RequiredArgsConstructor
public enum Timers {
    INVINCIBILITY(InvincibilityTimer.class),
    PVP(PvPTimer.class),
    BORDER(BorderTimer.class),
    ROLES(RoleTimer.class);

    private final Class<? extends CustomTimer> clazz;
    private CustomTimer customTimer;

    public void setCustomTimer(CustomTimer customTimer) {
        this.customTimer = customTimer;
    }

    @SneakyThrows
    public static void handleStart() {
        for (Timers timers : values()) {
            timers.setCustomTimer(timers.getClazz().newInstance());
            timers.getCustomTimer().onStart();
        }
    }

    public boolean isLoading() {
        return customTimer == null || customTimer.getTimer() > 0;
    }
}
