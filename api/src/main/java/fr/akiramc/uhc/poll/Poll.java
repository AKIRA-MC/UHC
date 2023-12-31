package fr.akiramc.uhc.poll;

import java.util.Collection;
import java.util.UUID;

public interface Poll {
    String getId();

    String getQuestion();

    int getYes();

    void setYes(int yes);

    int getNo();

    void setNo(int no);

    Collection<UUID> getVoters();

    void addVoter(UUID uuid);

    void removeVoter(UUID uuid);
}
