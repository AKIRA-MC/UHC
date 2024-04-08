package fr.akiramc.uhc.minigame.match;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.minigame.match.impl.rockpaperscissors.RockPaperScissorsType;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class MatchPlayer {
    private final GameEngine gameEngine;

    private final Player player;
    private final GameProfile profile;

    // for connect4 and tic tac toe
    private final List<Integer> board = new ArrayList<>();

    // for rock paper scissors
    private RockPaperScissorsType type = null;

    private boolean canPlay = false;

    public MatchPlayer(GameEngine gameEngine, Player player) {
        this.gameEngine = gameEngine;
        this.player = player;
        this.profile = gameEngine.getProfileHandler().getProfile(player);
    }
}
