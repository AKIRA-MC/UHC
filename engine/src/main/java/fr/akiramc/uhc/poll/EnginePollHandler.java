package fr.akiramc.uhc.poll;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.scheduler.Scheduler;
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

        Bukkit.broadcastMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(" §8» §6§lNouveau sondage !");
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("  §7■ §6Temps: §e" + seconds + " secondes");
        Bukkit.broadcastMessage("  §7■ §6Info: §e" + question);
        Bukkit.broadcastMessage(" ");
        TextComponent voteComponent = new TextComponent(" §2[§a✔ Voter§2]");
        TextComponent pollsComponent = new TextComponent(" §3[§b✎ Sondages§3]");
        voteComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/poll open " + id));
        pollsComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/poll list"));
        Bukkit.spigot().broadcast(voteComponent, pollsComponent);
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
    }

    @Override
    public void endPoll(Poll poll, boolean forcedStop) {
        poll.setActive(false);
        poll.setForcedStop(forcedStop);
        poll.setTimeStamp(0);

        Bukkit.broadcastMessage("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+");
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(" §8» §a§lRésultats du sondage !");
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("  §7■ §6Question: §e" + poll.getQuestion());
        Bukkit.broadcastMessage("  §7■ §6Résultats: §a" + poll.getYes() + " oui §epour §c" + poll.getNo() + " non");
        Bukkit.broadcastMessage(" ");
        TextComponent pollsComponent = new TextComponent(" §3[§b✎ Liste de sondages§3]");
        pollsComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/poll list"));
        Bukkit.spigot().broadcast(pollsComponent);
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("§f§m+-------§a§m-------§2§m--------------§a§m-------§f§m-------+");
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
