package fr.akiramc.uhc.poll;

import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;

import java.util.*;

@RequiredArgsConstructor
public class EnginePollHandler implements PollHandler {
    private final GameEngine gameEngine;
    private final Map<String, EnginePoll> pollMap = new HashMap<>();

    @Override
    public void startPoll(String question, UUID uuid, int seconds) {
        String id = "#" + UUID.randomUUID().toString().substring(0, 6);
        EnginePoll poll = new EnginePoll(id, uuid, question);
        poll.setBaseTime(seconds);
        poll.setTimeStamp(seconds);

        this.pollMap.put(id, poll);

        new Scheduler.Builder()
                .asTimerTask(20L)
                .addSupplierCanceller(() -> !poll.isActive())
                .addSupplierCanceller(() -> poll.getTimeStamp() <= 0, () -> endPoll(poll, false))
                .asTask(() -> poll.setTimeStamp(poll.getTimeStamp() - 1))
                .run();

        Bukkit.broadcastMessage(CC.prefix("Le sondage §a" + id + " §fvient actuellement d'être §elancé§f."));
        Bukkit.broadcastMessage(CC.prefix("Pour plus §ad'informations§f faites la commande §6/§epoll list"));
    }

    @Override
    public void endPoll(Poll poll, boolean forcedStop) {
        poll.setActive(false);
        poll.setForcedStop(forcedStop);
        poll.setTimeStamp(0);

        Bukkit.broadcastMessage(CC.prefix("Le sondage §a" + poll.getId() + " §fvient actuellement de §efinir§f."));
        Bukkit.broadcastMessage(CC.prefix("Pour plus §ad'informations§f faites la commande §6/§epoll list"));
    }

    @Override
    public void vote(Poll poll, UUID uuid, boolean vote) {
        if (vote) {
            poll.addYes();
        } else {
            poll.addNo();
        }
        poll.addVoter(uuid, vote);
    }

    @Override
    public Poll getPoll(String id) {
        return this.pollMap.get(id);
    }

    @Override
    public Poll getActivePoll() {
        for (Poll poll : this.getPolls()) {
            if (poll.isActive()) {
                return poll;
            }
        }
        return null;
    }

    @Override
    public Collection<Poll> getPolls() {
        return Collections.unmodifiableCollection(this.pollMap.values());
    }
}
