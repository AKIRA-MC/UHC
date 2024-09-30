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
            sender.sendMessage(CC.prefix("§cTu ne peux pas te défier toi-même.", CC.UHC_PREFIX));
            return;
        }

        EngineGameProfile senderProfile = gameEngine.getProfileHandler().getProfile(sender);
        EngineGameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
        for (DuelRequest duelRequest : targetProfile.getDuelRequests()) {
            if (duelRequest.getSender().equals(senderProfile)) {
                sender.sendMessage(CC.prefix("§cTu as déjà envoyé une demande de duel à ce joueur.", CC.UHC_PREFIX));
                return;
            }
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new DuelRequestMenu(gameEngine, senderProfile, targetProfile));
    }

    @Command(names = "accept", description = "Accepte une demande de duel")
    public void acceptDuelRequest(Player sender, @Param(name = "player") Player target) {
        if (sender.equals(target)) {
            sender.sendMessage(CC.prefix("§cTu ne peux pas te défier toi-même.", CC.UHC_PREFIX));
            return;
        }

        EngineGameProfile senderProfile = gameEngine.getProfileHandler().getProfile(sender);
        EngineGameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
        for (DuelRequest duelRequest : senderProfile.getDuelRequests()) {
            if (duelRequest.getSender().equals(targetProfile)) {
                senderProfile.getDuelRequests().remove(duelRequest);
                duelRequest.accept();
                return;
            }
        }

        sender.sendMessage(CC.prefix("§cTu n'as pas reçu de demande de duel de ce joueur.", CC.UHC_PREFIX));
    }
}
