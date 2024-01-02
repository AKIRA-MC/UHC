package fr.akiramc.uhc.poll;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
@RequiredArgsConstructor
public class EnginePoll implements Poll {
    private final String id;
    private final UUID author;
    private final String question;

    private final long createdAt = System.currentTimeMillis();

    private int baseTime;
    private int timeStamp = 0;

    private int yes = 0;
    private int no = 0;

    private boolean active = true;
    private boolean forcedStop = false;

    private final Map<UUID, Boolean> voters = new HashMap<>();

    @Override
    public void addYes() {
        this.yes++;
    }

    @Override
    public void addNo() {
        this.no++;
    }

    @Override
    public void addVoter(UUID uuid, boolean vote) {
        this.voters.put(uuid, vote);
    }

    @Override
    public Map<UUID, Boolean> getVoters() {
        return Collections.unmodifiableMap(voters);
    }
}
