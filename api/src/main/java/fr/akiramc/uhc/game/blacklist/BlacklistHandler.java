package fr.akiramc.uhc.game.blacklist;

import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCBlacklist;

import java.util.Map;
import java.util.UUID;

public interface BlacklistHandler {

    Map<UUID, UHCBlacklist> getBlacklist();

    void initializeBlacklist(UUID uniqueId);

    void addBlacklist(UHCBlacklist blacklist);

    void removeBlacklist(UHCBlacklist blacklist);

    void removeBlacklist(UUID uniqueId);
}
