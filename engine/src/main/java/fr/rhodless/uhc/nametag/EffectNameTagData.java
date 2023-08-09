package fr.rhodless.uhc.nametag;

import fr.rhodless.bukkit.hologram.Hologram;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class EffectNameTagData {
    private final Map<UUID, Hologram> players;
}
