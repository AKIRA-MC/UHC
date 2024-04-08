package fr.akiramc.uhc.module.event;

import org.bukkit.inventory.ItemStack;

public abstract class ModuleEvent {
    private final String name;
    private boolean active = true;

    public ModuleEvent(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public abstract ItemStack getDisplay();
}
