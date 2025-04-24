package fr.akiramc.uhc.game.scenario.configuration.list.number;

import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;

public abstract class NumberConfiguration implements ScenarioConfiguration {
    private final String name;
    private final String currency;
    private int value;

    public NumberConfiguration(String name, String currency, int defaultValue) {
        this.name = name;
        this.currency = currency;
        this.value = defaultValue;
    }

    @Override
    public String toString() {
        return value + currency;
    }

    @Override
    public String getName() {
        return name;
    }

    public String getCurrency() {
        return currency;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public abstract int minValue();

    public abstract int maxValue();

    public abstract NumberConfigurationType getType();

    public enum NumberConfigurationType {
        NORMAL(1, 5, 10),
        LOT(5, 10, 20),
        MUCH(10, 50, 100),
        EXTREME(20, 100, 500);

        private final int min;
        private final int normal;
        private final int max;

        NumberConfigurationType(int min, int normal, int max) {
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
