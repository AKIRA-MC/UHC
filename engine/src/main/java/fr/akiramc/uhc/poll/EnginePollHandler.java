package fr.akiramc.uhc.poll;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.command.EngineCommandHandler;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.poll.command.PollCommand;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;

import java.util.*;

public class EnginePollHandler implements PollHandler {
    private final GameEngine gameEngine;

    private final Map<String, EnginePoll> pollMap = new HashMap<>();

    public EnginePollHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommandWithSubCommands(new PollCommand(gameEngine));
    }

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

        Bukkit.broadcastMessage("§8§m+---------------------------+");
        Bukkit.broadcastMessage(CC.prefix("§6§lNOUVEAU SONDAGE"));
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(" §8» §e" + question);
        TextComponent voteComponent = new TextComponent(" §8» §a[§2✔ §aVoter§a]");
        TextComponent pollsComponent = new TextComponent(" §e[§6§l✦ §eSondages]");
        voteComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/poll open " + id));
        pollsComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/poll list"));
        Bukkit.spigot().broadcast(voteComponent, pollsComponent);
        Bukkit.broadcastMessage("§8§m+---------------------------+");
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
