package fr.akiramc.uhc.poll;

import java.util.Collection;

public interface PollHandler {
    void startPoll(String question);

    void endPoll(String id);

    void vote(String id, boolean yes);

    Poll getPoll(String id);

    Collection<Poll> getPolls();
}
