package fr.akiramc.uhc.game.scenario.configuration.list.timer;

import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;

public abstract class TimerConfiguration implements ScenarioConfiguration {
    private final String name;
    private int value;

    public TimerConfiguration(String name, int defaultValue) {
        this.name = name;
        this.value = defaultValue;
    }

    @Override
    public String getName() {
        return name;
    }

    public int getValue() {
        return this.value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return TimeUtil.niceTime(value);
    }

    public abstract int minValue();

    public abstract int maxValue();

    public abstract TimerConfigurationType getType();

    public enum TimerConfigurationType {
        LITTLE(60 / 2, 60, 60 * 5),
        NORMAL(60, 5 * 60, 10 * 60),
        LOT(5 * 60, 10 * 60, 30 * 60);

        private final int min;
        private final int normal;
        private final int max;

        TimerConfigurationType(int min, int normal, int max) {
            this.min = min;
            this.normal = normal;
            this.max = max;
        }

        public int getMin() {
            return min;
        }

        public int getNormal() {
            return normal;
        }

        public int getMax() {
            return max;
        }
    }

}
