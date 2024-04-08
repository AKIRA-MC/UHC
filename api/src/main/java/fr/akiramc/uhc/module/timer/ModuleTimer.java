package fr.akiramc.uhc.module.timer;

import org.bukkit.inventory.ItemStack;

public abstract class ModuleTimer {
    private final String name;
    private int timer = 0;
    private int initialDuration;
    private int minValue;
    private int maxValue;

    private int firstChangement = 10 * 60;
    private int secondChangement = 5 * 60;
    private int thirdChangement = 60;

    public ModuleTimer(String name, int initialDuration, int minValue, int maxValue) {
        this.name = name;
        this.initialDuration = initialDuration;
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public ModuleTimer(String name, int initialDuration, int minValue, int maxValue, int firstChangement,
                       int secondChangement, int thirdChangement) {
        this.name = name;
        this.initialDuration = initialDuration;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.firstChangement = firstChangement;
        this.secondChangement = secondChangement;
        this.thirdChangement = thirdChangement;
    }

    public abstract ItemStack getDisplay();

    public abstract void onEnable();

    public int getTimer() {
        return timer;
    }

    public void setTimer(int timer) {
        this.timer = timer;
    }

    public String getName() {
        return name;
    }

    public int getInitialDuration() {
        return initialDuration;
    }

    public void setInitialDuration(int initialDuration) {
        this.initialDuration = initialDuration;
    }

    public int getMinValue() {
        return minValue;
    }

    public void setMinValue(int minValue) {
        this.minValue = minValue;
    }

    public int getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(int maxValue) {
        this.maxValue = maxValue;
    }

    public int getFirstChangement() {
        return firstChangement;
    }

    public void setFirstChangement(int firstChangement) {
        this.firstChangement = firstChangement;
    }

    public int getSecondChangement() {
        return secondChangement;
    }

    public void setSecondChangement(int secondChangement) {
        this.secondChangement = secondChangement;
    }

    public int getThirdChangement() {
        return thirdChangement;
    }

    public void setThirdChangement(int thirdChangement) {
        this.thirdChangement = thirdChangement;
    }
}
