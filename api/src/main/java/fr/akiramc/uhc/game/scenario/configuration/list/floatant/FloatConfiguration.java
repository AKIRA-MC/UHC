package fr.akiramc.uhc.game.scenario.configuration.list.floatant;

import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;

public abstract class FloatConfiguration implements ScenarioConfiguration {
    private final String name;
    private final String currency;
    private float value;

    public FloatConfiguration(String name, String currency, float defaultValue) {
        this.name = name;
        this.currency = currency;
        this.value = defaultValue;
    }

    @Override
    public String getName() {
        return name;
    }

    public String getCurrency() {
        return currency;
    }

    public float getValue() {
        return value;
    }

    public void setValue(float value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value + currency;
    }

    public abstract float minValue();

    public abstract float maxValue();

    public abstract FloatConfigurationType getType();

    public enum FloatConfigurationType {
        NORMAL(0.5F, 1F, 3F),
        LOT(0.5F, 5F, 10F);

        private final float min;
        private final float normal;
        private final float max;

        FloatConfigurationType(float min, float normal, float max) {
            this.min = min;
            this.normal = normal;
            this.max = max;
        }

        public float getMin() {
            return min;
        }

        public float getNormal() {
            return normal;
        }

        public float getMax() {
            return max;
        }
    }

}
