package fr.rhodless.uhc.game.scenario.configuration.timer;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TimerConfigurationType {
    LITTLE(60 / 2, 60, 60 * 5),
    NORMAL(60, 5 * 60, 10 * 60),
    LOT(5 * 60, 10 * 60, 30 * 60);

    private final int min;
    private final int normal;
    private final int max;
}
