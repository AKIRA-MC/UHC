package fr.akiramc.uhc.log;

import org.bukkit.entity.Player;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.UUID;

public interface LogHandler {

    Collection<LogProfile> getLogProfiles();

    LogProfile getLogProfile(Player player);

    @Nullable
    LogProfile getLogProfile(UUID uniqueId);

    void announceLog(Player player, AbstractLog log);

}
