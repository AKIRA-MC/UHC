package fr.akiramc.uhc.minigame.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.minigame.DuelRequest;
import fr.akiramc.uhc.minigame.menu.DuelRequestMenu;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class DuelCommand {
    private final GameEngine gameEngine;

    @Command(names = "duel", description = "Envoie une demande de duel")
    public void duelPlayer(Player sender, @Param(name = "player") Player target) {
        if (sender.equals(target)) {
            sender.sendMessage(CC.error("Vous ne pouvez pas vous envoyer une demande de duel."));
            return;
        }

        EngineGameProfile senderProfile = GameEngine.getInstance().getProfileHandler().getProfile(sender);
        EngineGameProfile targetProfile = GameEngine.getInstance().getProfileHandler().getProfile(target);
        for (DuelRequest duelRequest : targetProfile.getDuelRequests()) {
            if (duelRequest.getSender().equals(senderProfile)) {
                sender.sendMessage(CC.error("Vous avez déjà envoyé une demande de duel à ce joueur."));
                return;
            }
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new DuelRequestMenu(senderProfile, targetProfile));
    }

    @Command(names = "accept", description = "Accepte une demande de duel")
    public void acceptDuelRequest(Player sender, @Param(name = "player") Player target) {
        if (sender.equals(target)) {
            sender.sendMessage(CC.error("Vous ne pouvez pas accepter votre propre demande de duel."));
            return;
        }

        EngineGameProfile senderProfile = GameEngine.getInstance().getProfileHandler().getProfile(sender);
        EngineGameProfile targetProfile = GameEngine.getInstance().getProfileHandler().getProfile(target);
        for (DuelRequest duelRequest : senderProfile.getDuelRequests()) {
            if (duelRequest.getSender().equals(targetProfile)) {
                senderProfile.getDuelRequests().remove(duelRequest);
                duelRequest.accept();
                return;
            }
        }

        sender.sendMessage(CC.error("Vous n'avez pas reçu de demande de duel de ce joueur."));
    }
}
