package fr.akiramc.uhc.team;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;

import java.util.*;

@Getter
@RequiredArgsConstructor
public class EngineTeam implements Team {
    private final UUID uniqueId = UUID.randomUUID();
    private final int index;

    private final String name;
    private final ChatColor chatColor;
    private final DyeColor dyeColor;
    private final String symbol;
    private final boolean invisible;

    private final List<UUID> members = new ArrayList<>();

    @Override
    public void addMember(UUID uuid) {
        this.members.add(uuid);
    }

    @Override
    public void removeMember(UUID uuid) {
        members.remove(uuid);
    }

    @Override
    public String getGroupName() {
        return index + chatColor.toString() + (symbol == null || symbol.isBlank() || symbol.isEmpty() ? "" : symbol + " ") + name;
    }

    @Override
    public Collection<UUID> getMembers() {
        return Collections.unmodifiableCollection(members);
    }

    @Override
    public String getPrefix() {
        return chatColor + (symbol == null || symbol.isBlank() || symbol.isEmpty() ? "" : symbol + " ");
    }
}
