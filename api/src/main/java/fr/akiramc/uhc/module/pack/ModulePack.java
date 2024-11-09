package fr.akiramc.uhc.module.pack;

import org.bukkit.inventory.ItemStack;

public abstract class ModulePack {
    private final String url;
    private final String cleanUrl;
    private final ItemStack itemStack;

    public ModulePack(String url, String cleanUrl, ItemStack itemStack) {
        this.url = url;
        this.cleanUrl = cleanUrl;
        this.itemStack = itemStack;
    }

    public String getUrl() {
        return url;
    }

    public String getCleanUrl() {
        return cleanUrl;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public abstract String getHash();
}
