package fr.rhodless.uhc.profile;

import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.profile.info.EngineGameProfile;
import lombok.Getter;
import org.bukkit.entity.Player;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
public class EngineGameProfileHandler implements GameProfileHandler {
    private final GameEngine plugin;

    private final Map<UUID, EngineGameProfile> profiles = new HashMap<>();

    public EngineGameProfileHandler(GameEngine plugin) {
        this.plugin = plugin;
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

        if (!profiles.containsKey(player.getUniqueId())) {
            this.profiles.put(player.getUniqueId(), new EngineGameProfile(player));
        }

        return this.profiles.get(player.getUniqueId());
    }

    @Override
    @Nullable
    public EngineGameProfile getProfile(UUID uuid) {
        return this.profiles.get(uuid);
    }
}
