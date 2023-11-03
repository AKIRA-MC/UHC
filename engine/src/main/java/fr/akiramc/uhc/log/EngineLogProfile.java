package fr.akiramc.uhc.log;

import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.*;

@Getter
public class EngineLogProfile implements LogProfile {

    private final UUID uniqueId;
    private final String name;

    private final List<AbstractLog> logsArray;

    public EngineLogProfile(Player player) {
        this.uniqueId = player.getUniqueId();
        this.name = player.getName();
        this.logsArray = new ArrayList<>();
    }

    @Override
    public Collection<AbstractLog> getLogs() {
        return Collections.unmodifiableCollection(logsArray);
    }

    @Override
    public void addLog(AbstractLog log) {
        logsArray.add(log);
    }

    @Override
    public void clearLogs() {
        logsArray.clear();
    }
}
