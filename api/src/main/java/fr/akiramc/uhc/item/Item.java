package fr.akiramc.uhc.item;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public abstract class Item {
    private final int slot;
    private final boolean onlyHost;
    private final String command;
    private final boolean spectator;
    private final boolean staff;

    /**
     * @param slot      la position de l'item
     * @param onlyHost  si l'item est seulement pour l'hôte
     * @param command   la commande à exécuter
     * @param spectator si l'item est pour les spectateurs
     * @param staff     si l'item est pour le staff
     */
    public Item(int slot, boolean onlyHost, String command, boolean spectator, boolean staff) {
        this.slot = slot;
        this.onlyHost = onlyHost;
        this.command = command;
        this.spectator = spectator;
        this.staff = staff;
    }

    public boolean isDisabledInStaffMode() {
        return false;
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

    public boolean isStaff() {
        return staff;
    }

    public void clicked(Player player, Player target) {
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
