package fr.akiramc.uhc.npc;

import net.minecraft.server.v1_8_R3.EntityPlayer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public interface NPC {
    UUID getId();

    void spawn(Location location);

    void equip(ItemStack weapon, ItemStack helmet, ItemStack chestplate, ItemStack leggings, ItemStack boots);

    void setMaxHealth(int maxHealth);

    void refreshNPC();

    Player getPlayer();

    EntityPlayer getEntity();

    void setSkin(String value, String signature);

    void despawn();

    void destroy();

    boolean hasSpawned();

    void attack(Player player);

    void navigateTo(Location location);

    void setProtected(boolean bool);

    void removeStuckAction();

    int getDelayTicks();

    int getCps();

    void setCps(int cps);

    void setReach(int reach);

    Object getCitizensNavigator();

    void setSpeedModifier(float speedModifier);
}