package fr.rhodless.uhc.game.scenario.configuration.number;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NumberConfigurationType {
    NORMAL(1, 5, 10),
    LOT(5, 10, 20),
    MUCH(10, 50, 100),
    EXTREME(20, 100, 500);

    private final int min;
    private final int normal;
    private final int max;
}
