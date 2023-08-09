package fr.rhodless.uhc.item;

import fr.rhodless.bukkit.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public abstract class Item {
    private final int slot;
    private final boolean onlyHost;
    private final String command;
    private final boolean spectator;

    /**
     * @param slot      la position de l'item
     * @param onlyHost  si l'item est seulement pour l'hôte
     * @param command   la commande à exécuter
     * @param spectator si l'item est pour les spectateurs
     */
    public Item(int slot, boolean onlyHost, String command, boolean spectator) {
        this.slot = slot;
        this.onlyHost = onlyHost;
        this.command = command;
        this.spectator = spectator;
    }

    /**
     * Permet de récupérer l'item.
     *
     * @return l'item
     */
    public abstract ItemStack getItemStack();

    /**
     * Permet de récupérer la position de l'item.
     *
     * @return la position de l'item
     */
    public int getSlot() {
        return slot;
    }

    /**
     * Permet de savoir si l'item est seulement pour l'hôte.
     *
     * @return si l'item est seulement pour l'hôte
     */
    public boolean isOnlyHost() {
        return onlyHost;
    }

    /**
     * Permet de récupérer la commande à exécuter.
     *
     * @return la commande à exécuter
     */
    public String getCommand() {
        return command;
    }

    public boolean isSpectator() {
        return spectator;
    }

    public void clicked(Player player) {
    }

    public ItemStack format(Material material, String name, ChatColor color, boolean glow) {
        return format(new ItemStack(material), name, color, glow);
    }

    public ItemStack format(ItemStack itemStack, String name, ChatColor color, boolean glow) {
        ItemBuilder builder = new ItemBuilder(itemStack).setName(color.toString() + ChatColor.BOLD + name + " §8▪ §fClic-droit");
        if (glow) {
            builder.addEnchant(Enchantment.DURABILITY, 1);
        }
        builder.hideItemFlags();

        return builder.toItemStack();
    }
}
