package fr.akiramc.uhc.team;

import org.bukkit.ChatColor;

import java.util.Collection;
import java.util.UUID;

public interface Team {
    UUID getUniqueId();

    String getName();

    ChatColor getChatColor();

    Collection<UUID> getMembers();

    void addMember(UUID uuid);

    void removeMember(UUID uuid);
}
