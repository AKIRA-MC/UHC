package fr.akiramc.uhc.team;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;

import java.util.Collection;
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

    Collection<UUID> getMembers();

    void addMember(UUID uuid);

    void removeMember(UUID uuid);

    String getGroupName();
}
