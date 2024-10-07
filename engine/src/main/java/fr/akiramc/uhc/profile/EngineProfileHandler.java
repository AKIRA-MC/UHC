package fr.akiramc.uhc.profile;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.npc.EngineNPC;
import fr.akiramc.uhc.profile.command.ProfileCommand;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class EngineProfileHandler implements GameProfileHandler {
    private final GameEngine gameEngine;

    private final EngineGameProfile defaultNPCProfile;

    private final Map<UUID, EngineGameProfile> profiles = new HashMap<>();

    public EngineProfileHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        this.defaultNPCProfile = new EngineGameProfile(gameEngine, null, "NPC", UUID.randomUUID());
        this.defaultNPCProfile.setNpc(true);

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new ProfileCommand(gameEngine));
    }

    @Override
    public Collection<EngineGameProfile> getProfiles() {
        return profiles.values();
    }

    @Override
    public EngineGameProfile getProfile(Player player) {
        if (player == null) {
            return null;
        }

        if (player.hasMetadata(EngineNPC.NPC_METADATA)) {
            return this.defaultNPCProfile;
        }

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        if (!profiles.containsKey(player.getUniqueId())) {
            this.profiles.put(player.getUniqueId(), new EngineGameProfile(gameEngine, module, player));
        }

        return this.profiles.get(player.getUniqueId());
    }

    @Override
    public EngineGameProfile getProfile(UUID uuid) {
        return this.profiles.get(uuid);
    }

    @Override
    public GameProfile getProfile(String name) {
        return this.profiles.values().stream().filter(profile -> profile.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }
}
