package fr.akiramc.uhc.nametag;

import org.bukkit.entity.Player;

import java.util.Collection;

public interface EffectNameTagAdapter {
    Collection<BufferedEffectNameTag> getPlate(Player player);
}
