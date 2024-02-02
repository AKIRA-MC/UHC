package fr.akiramc.uhc.poll.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.poll.Poll;
import fr.akiramc.uhc.poll.PollHandler;
import fr.akiramc.uhc.poll.menu.PollViewMenu;
import fr.akiramc.uhc.poll.menu.PollVoteMenu;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(displayName = "Voter", names = {"vote", "poll", "sondage"}, helpCommand = "help")
public class PollCommand {

    private final GameEngine gameEngine;

    @SubCommand(names = {"create"}, description = "Permet de créer un sondage")
    public void create(Player player, @Param(name = "seconds") int duration, @Param(name = "question", wildcard = true) String question) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        PollHandler pollHandler = gameEngine.getPollHandler();
        Poll poll = pollHandler.getActivePoll();

        if (poll != null) {
            player.sendMessage(CC.error("Il semblerait qu'un sondage soit déjà en cours."));
            return;
        }

        pollHandler.startPoll(question, player.getUniqueId(), duration);
    }

    @SubCommand(names = {"stop"}, description = "Permet de stop un sondage")
    public void stop(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous devez être hôte pour effectuer cette commande."));
            return;
        }

        PollHandler pollHandler = gameEngine.getPollHandler();
        Poll poll = pollHandler.getActivePoll();

        if (poll == null) {
            player.sendMessage(CC.error("Il semblerait que aucun sondage ne soit actif pour le moment."));
            return;
        }

        pollHandler.endPoll(poll, true);
    }

    @SubCommand(names = {"list"}, description = "Liste de tous les sondage")
    public void list(Player player) {
        BukkitAPI.getMenuHandler().openMenu(player, new PollViewMenu(gameEngine));
    }

    @SubCommand(names = {"vote"}, description = "Permet de voter un sondage")
    public void vote(Player player, @Param(name = "vote") boolean vote) {
        PollHandler pollHandler = gameEngine.getPollHandler();
        Poll poll = pollHandler.getActivePoll();

        if (poll == null) {
            player.sendMessage(CC.error("Il semblerait que aucun sondage ne soit actif pour le moment."));
            return;
        }

        Map<UUID, Boolean> voters = poll.getVoters();

        if (voters.containsKey(player.getUniqueId())) {
            player.sendMessage(CC.error("Il semblerait que vous ayez déjà voté pour ce sondage."));
            return;
        }

        pollHandler.vote(poll, player.getUniqueId(), vote);
        player.sendMessage(CC.prefix("Vous avez voté " + (vote ? "§apour" : "§ccontre") + " §fà la question §a" + poll.getQuestion() + "§f."));
    }

    @SubCommand(names = {"open"}, description = "Permet de voir un sondage")
    public void open(Player player, @Param(name = "id") String id) {
        PollHandler pollHandler = gameEngine.getPollHandler();
        Poll poll = pollHandler.getPoll(id);

        if (poll == null || !poll.isActive()) {
            player.sendMessage(CC.error("Il semblerait que ce sondage n'existe pas."));
            return;
        }

        if (poll.getVoters().containsKey(player.getUniqueId())) {
            player.sendMessage(CC.error("Il semblerait que vous ayez déjà voté pour ce sondage."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new PollVoteMenu(gameEngine, poll));
    }
}
