package fr.akiramc.uhc.profile.info.alert;

import org.bukkit.inventory.ItemStack;

import java.util.Map;

public interface Alert {
    String getName();

    ItemStack getIcon();

    long getTime();

    boolean isActive();

    void onEnable();

    Map<String, String> getVariables();
}
