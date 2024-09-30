package fr.akiramc.uhc.minigame;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.minigame.match.Match;
import fr.akiramc.uhc.minigame.match.MatchType;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

@Getter
@Setter
public class DuelRequest {
    private final GameEngine gameEngine;
    private final GameProfile sender;
    private final GameProfile receiver;
    private final MatchType matchType;
    private boolean expired = false;

    public DuelRequest(GameEngine gameEngine, GameProfile sender, GameProfile receiver, MatchType matchType) {
        this.gameEngine = gameEngine;
        this.sender = sender;
        this.receiver = receiver;
        this.matchType = matchType;
    }

    public void accept() {
        Player player = sender.getPlayer();
        Player target = receiver.getPlayer();

        if (player == null || target == null) {
            return;
        }

        Match match = matchType.createMatch(gameEngine, player, target);
        if (match == null) {
            player.sendMessage(CC.prefix("§cUne erreur est survenue lors de la création du match.", CC.UHC_PREFIX));
            target.sendMessage(CC.prefix("§cUne erreur est survenue lors de la création du match.", CC.UHC_PREFIX));
            return;
        }

        match.start(player, target);
    }
}
