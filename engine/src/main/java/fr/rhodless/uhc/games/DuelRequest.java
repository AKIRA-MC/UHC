package fr.rhodless.uhc.games;

import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.games.match.Match;
import fr.rhodless.uhc.games.match.MatchType;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

@Getter
@Setter
public class DuelRequest {
    private final GameProfile sender;
    private final GameProfile receiver;
    private final MatchType matchType;
    private boolean expired = false;

    public DuelRequest(GameProfile sender, GameProfile receiver, MatchType matchType) {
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

        Match match = matchType.createMatch(player, target);
        if (match == null) {
            player.sendMessage(CC.error("Une erreur est survenue lors de la création du match."));
            target.sendMessage(CC.error("Une erreur est survenue lors de la création du match."));
            return;
        }

        match.start(player, target);
    }
}
