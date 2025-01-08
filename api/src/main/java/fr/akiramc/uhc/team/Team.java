package fr.akiramc.uhc.team;

import fr.akiramc.uhc.profile.info.plate.ProfilePlate;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface Team {
    UUID getUniqueId();

    int getIndex();

    String getName();
    
    String getPrefix();

    ChatColor getChatColor();

    DyeColor getDyeColor();

    String getSymbol();

    boolean isInvisible();

    List<UUID> getMembers();

    void addMember(UUID uuid);

    void removeMember(UUID uuid);

    String getGroupName();

    ItemStack getBanner();

    boolean isAlive();

    ProfilePlate getPlate();

    void setPlate(ProfilePlate plate);
}
