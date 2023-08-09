package fr.rhodless.uhc.nametag;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

public interface EffectNameTagAdapter {
    Collection<BufferedEffectNameTag> getPlate(Player player);
}
