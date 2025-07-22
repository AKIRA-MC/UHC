package fr.akiramc.uhc.game.blacklist;

import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCBlacklist;

import java.util.Map;
import java.util.UUID;

public interface BlacklistHandler {
    Map<UUID, UHCBlacklist> getBlacklist();

    UHCBlacklist getBlacklist(UUID uniqueId);

    void addBlacklist(UHCBlacklist blacklist);

    void removeBlacklist(UUID uniqueId);
}
