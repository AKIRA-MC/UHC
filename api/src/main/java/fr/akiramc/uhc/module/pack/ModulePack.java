package fr.akiramc.uhc.module.pack;

import org.bukkit.inventory.ItemStack;

public class ModulePack {
    private final String url;
    private final ItemStack itemStack;

    public ModulePack(String url, ItemStack itemStack) {
        this.url = url;
        this.itemStack = itemStack;
    }

    public String getUrl() {
        return url;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }
}
