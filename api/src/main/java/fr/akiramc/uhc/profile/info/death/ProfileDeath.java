package fr.akiramc.uhc.profile.info.death;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface ProfileDeath {
    Player getKiller();

    Location getDeathLocation();

    void start();

    void respawn(Location nullableLocation);

    void end();

    ItemStack[] getInventory();

    void setInventory(ItemStack[] inventory);

    ItemStack[] getArmor();

    void setArmor(ItemStack[] armor);
}
