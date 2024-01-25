package fr.akiramc.uhc.minigame.match.impl.rockpaperscissors;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.minigame.match.Match;
import fr.akiramc.uhc.minigame.match.MatchPlayer;
import fr.akiramc.uhc.minigame.match.MatchType;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

@Getter
@Setter
public class RockPaperScissorsMatch extends Match {
    private final RockPaperScissorsMenu menu = new RockPaperScissorsMenu(this);
    private RockPaperScissorsState state = RockPaperScissorsState.SELECTING;
    private int timeLeft = 10;

    public RockPaperScissorsMatch(Player playerA, Player playerB) {
        super(playerA, playerB);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (timeLeft <= 1) {
                    state = RockPaperScissorsState.RESULT;
                    broadcast(Sound.LEVEL_UP);
                    cancel();
                    return;
                }

                broadcast(Sound.ORB_PICKUP);
                timeLeft--;
            }
        }.runTaskTimer(GameAPI.getPlugin(), 20, 20);
    }

    @Override
    public MatchType getDuelType() {
        return MatchType.ROCK_PAPER_SCISSORS;
    }

    @Override
    public Menu getMenu() {
        return menu;
    }

    public MatchPlayer getWinner() {
        MatchPlayer playerA = getPlayerA();
        MatchPlayer playerB = getPlayerB();

        if (playerA.getType() == null) {
            return playerB;
        } else if (playerB.getType() == null) {
            return playerA;
        } else {
            AbstractRockPaperScissors typeA = playerA.getType().getAbstractRockPaperScissors();
            AbstractRockPaperScissors typeB = playerB.getType().getAbstractRockPaperScissors();

            if (typeA == typeB) {
                return null;
            } else if (typeA.getWin() == typeB.getDraw()) {
                return playerA;
            } else {
                return playerB;
            }
        }
    }
}
