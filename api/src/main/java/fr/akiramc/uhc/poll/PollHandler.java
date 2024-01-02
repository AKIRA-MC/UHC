package fr.akiramc.uhc.poll;

import java.util.Collection;
import java.util.UUID;

public interface PollHandler {
    void startPoll(String question, UUID uuid, int seconds);

    void endPoll(Poll poll, boolean forcedStop);

    void vote(Poll poll, UUID uuid, boolean yes);

    Poll getPoll(String id);

    Poll getActivePoll();

    Collection<Poll> getPolls();
}
