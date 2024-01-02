package fr.akiramc.uhc.poll;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface Poll {
    String getId();

    UUID getAuthor();

    String getQuestion();

    long getCreatedAt();

    boolean isActive();

    void setActive(boolean active);

    boolean isForcedStop();

    void setForcedStop(boolean forcedStop);

    int getBaseTime();

    void setBaseTime(int baseTime);

    int getTimeStamp();

    void setTimeStamp(int timeStamp);

    int getYes();

    void addYes();

    int getNo();

    void addNo();

    Map<UUID, Boolean> getVoters();

    void addVoter(UUID uuid, boolean vote);
}
