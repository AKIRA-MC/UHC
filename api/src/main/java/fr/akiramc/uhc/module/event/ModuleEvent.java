package fr.akiramc.uhc.module.event;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public abstract class ModuleEvent {
    private final String name;
    private boolean active = true;
    private int percentage = getDefaultPercentage();

    private boolean wasEnabled = false;

    public ModuleEvent(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }

    public int getPercentage() {
        return percentage;
    }

    public void setPercentage(int percentage) {
        this.percentage = percentage;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isWasEnabled() {
        return wasEnabled;
    }

    public void setWasEnabled(boolean wasEnabled) {
        this.wasEnabled = wasEnabled;
    }

    protected abstract int getDefaultPercentage();

    public abstract ItemStack getDisplay();

    public abstract void onEnable(ModuleEvent moduleEvent);

    public abstract List<String> getDescription();
}
