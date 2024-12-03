package fr.akiramc.uhc.game.blacklist;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.server.bukkit.impl.uhc.ClientUHCBlacklist;
import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCBlacklist;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.blacklist.command.BlacklistCommand;
import lombok.Getter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class EngineBlacklistHandler implements BlacklistHandler {
    private final GameEngine gameEngine;
    private final EngineGameHandler gameHandler;

    private final Map<UUID, ClientUHCBlacklist> blacklists = new HashMap<>();

    public EngineBlacklistHandler(GameEngine gameEngine, EngineGameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommandWithSubCommands(new BlacklistCommand(gameEngine));
    }

    @Override
    public void initializeBlacklist(UUID uniqueId) {
        ProfileHandler profileHandler = API.getProfileHandler();
        profileHandler.loadProfile(uniqueId, profile -> {
            if (profile == null) {
                return;
            }

            this.blacklists.clear();
            profile.getBlacklists().getBlacklistedPlayers().forEach(blacklist -> {
                ClientUHCBlacklist uhcBlacklist = new ClientUHCBlacklist(blacklist.getUniqueId(), blacklist.getReason(), blacklist.getExecutedAt());
                this.blacklists.put(blacklist.getUniqueId(), uhcBlacklist);
            });
        });
    }

    @Override
    public Map<UUID, UHCBlacklist> getBlacklist() {
        return Collections.unmodifiableMap(blacklists);
    }

    @Override
    public void addBlacklist(UHCBlacklist blacklist) {
        blacklists.put(blacklist.getUniqueId(), (ClientUHCBlacklist) blacklist);
    }

    @Override
    public void removeBlacklist(UUID uniqueId) {
        blacklists.remove(uniqueId);
    }
}
