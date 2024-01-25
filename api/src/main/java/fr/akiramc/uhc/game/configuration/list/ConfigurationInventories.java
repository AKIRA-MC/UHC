package fr.akiramc.uhc.game.configuration.list;

import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.UUID;

public interface ConfigurationInventories {
    ItemStack[] getStartInventory();

    void setStartInventory(ItemStack[] startInventory);

    ItemStack[] getStartArmor();

    void setStartArmor(ItemStack[] startArmor);

    UUID getInventoryEditor();

    void setInventoryEditor(@Nullable UUID uuid);
}
