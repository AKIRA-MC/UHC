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
    private final boolean spectator;
    private final boolean staff;

    public Item(int slot, boolean onlyHost, boolean spectator, boolean staff) {
        this.slot = slot;
        this.onlyHost = onlyHost;
        this.spectator = spectator;
        this.staff = staff;
    }

    public abstract void clicked(Player player, Player target);

    public boolean isDisabledInStaffMode() {
        return false;
    }

    public ItemStack getItemStack() {
        return null;
    }

    public ItemStack getItemStack(Player player) {
        return getItemStack();
    }

    public int getSlot() {
        return slot;
    }

    public boolean isOnlyHost() {
        return onlyHost;
    }

    public boolean isSpectator() {
        return spectator;
    }

    public boolean isStaff() {
        return staff;
    }

    public ItemStack format(Material material, String name, ChatColor color, boolean glow) {
        return format(new ItemStack(material), name, color, glow);
    }

    public ItemStack format(ItemStack itemStack, String name, ChatColor color, boolean glow) {
        ItemBuilder builder = new ItemBuilder(itemStack).setName(color.toString() + ChatColor.BOLD + name + " §8▪ §7Clic-droit");
        if (glow) {
            builder.addEnchant(Enchantment.DURABILITY, 1);
        }
        builder.hideItemFlags();

        return builder.toItemStack();
    }
}
