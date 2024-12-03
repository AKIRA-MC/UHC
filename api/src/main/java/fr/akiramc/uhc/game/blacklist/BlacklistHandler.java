package fr.akiramc.uhc.game.blacklist;

import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCBlacklist;

import java.util.Map;
import java.util.UUID;

public interface BlacklistHandler {
    void initializeBlacklist(UUID uniqueId);

    Map<UUID, UHCBlacklist> getBlacklist();

    void addBlacklist(UHCBlacklist blacklist);

    void removeBlacklist(UUID uniqueId);
}
