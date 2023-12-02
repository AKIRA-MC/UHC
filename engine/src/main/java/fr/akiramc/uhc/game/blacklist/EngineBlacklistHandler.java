package fr.akiramc.uhc.game.blacklist;

import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.server.bukkit.impl.uhc.ClientUHCBlacklist;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCBlacklist;
import fr.akiramc.uhc.game.EngineGameHandler;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class EngineBlacklistHandler implements BlacklistHandler {

    private final EngineGameHandler gameHandler;
    private final Map<UUID, ClientUHCBlacklist> blacklisted = new HashMap<>();

    @Override
    public Map<UUID, UHCBlacklist> getBlacklist() {
        return Collections.unmodifiableMap(blacklisted);
    }

    @Override
    public void initializeBlacklist(UUID uniqueId) {
        ProfileHandler profileHandler = API.getProfileHandler();
        profileHandler.loadProfile(uniqueId, profile -> {
            if (profile == null) {
                return;
            }

            this.blacklisted.clear();
            profile.getBlacklists().getBlacklistedPlayers().forEach(blacklist -> {
                this.blacklisted.put(blacklist.getUniqueId(), new ClientUHCBlacklist(blacklist.getUniqueId(), blacklist.getReason(), blacklist.getExecutedAt()));
            });
        });
    }

    @Override
    public void addBlacklist(UHCBlacklist blacklist) {
        blacklisted.put(blacklist.getUniqueId(), (ClientUHCBlacklist) blacklist);
    }

    @Override
    public void removeBlacklist(UHCBlacklist blacklist) {
        blacklisted.remove(blacklist.getUniqueId());
    }

    @Override
    public void removeBlacklist(UUID uniqueId) {
        blacklisted.remove(uniqueId);
    }


}
