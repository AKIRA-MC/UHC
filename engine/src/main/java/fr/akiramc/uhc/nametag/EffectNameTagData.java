package fr.akiramc.uhc.nametag;

import fr.akiramc.bukkit.hologram.Hologram;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.EntityArmorStand;

import java.util.Map;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class EffectNameTagData {
    private final Map<UUID, EntityArmorStand> players;
}
