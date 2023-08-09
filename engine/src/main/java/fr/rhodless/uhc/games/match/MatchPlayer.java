package fr.rhodless.uhc.games.match;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.games.match.impl.rockpaperscissors.RockPaperScissorsType;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class MatchPlayer {
    private final Player player;
    private final GameProfile profile;

    // for connect4 and tic tac toe
    private final List<Integer> board = new ArrayList<>();

    // for rock paper scissors
    private RockPaperScissorsType type = null;

    private boolean canPlay = false;

    public MatchPlayer(Player player) {
        this.player = player;
        this.profile = GameAPI.getProfileHandler().getProfile(player);
    }
}
