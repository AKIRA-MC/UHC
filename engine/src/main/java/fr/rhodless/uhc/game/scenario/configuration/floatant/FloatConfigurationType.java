package fr.rhodless.uhc.game.scenario.configuration.floatant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FloatConfigurationType {
    NORMAL(0.5F, 1F, 3F),
    LOT(0.5F, 5F, 10F);

    private final float min;
    private final float normal;
    private final float max;
}
