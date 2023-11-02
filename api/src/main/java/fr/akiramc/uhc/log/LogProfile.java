package fr.akiramc.uhc.log;

import java.util.Collection;
import java.util.UUID;

public interface LogProfile {

    UUID getUniqueId();

    String getName();

    Collection<AbstractLog> getLogs();

    void addLog(AbstractLog log);

    void clearLogs();

}
