package fr.akiramc.uhc.minigame.match.impl.tictactoe;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.minigame.match.Match;
import fr.akiramc.uhc.minigame.match.MatchPlayer;
import fr.akiramc.uhc.minigame.match.MatchType;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

@Getter
public class TicTacToeMatch extends Match {
    private final GameEngine gameEngine;

    private final TicTacToeMenu menu;
    private TicTacToeWin ticTacToeWin = null;

    public TicTacToeMatch(GameEngine gameEngine, Player playerA, Player playerB) {
        super(gameEngine, playerA, playerB);
        this.gameEngine = gameEngine;

        this.menu = new TicTacToeMenu(gameEngine, this);
    }

    @Override
    public MatchType getDuelType() {
        return MatchType.CONNECT_4;
    }

    @Override
    public Menu getMenu() {
        return menu;
    }

    public void handleNextTurn() {
        MatchPlayer canPlay = getCanPlay();
        canPlay.setCanPlay(false);

        TicTacToeWin matchPlayerWinner = checkWin();
        if (matchPlayerWinner != null) {
            this.ticTacToeWin = matchPlayerWinner;

            broadcast(CC.prefix("§a" + matchPlayerWinner.getWinner().getPlayer().getName() + " §fa gagné la partie.", CC.UHC_PREFIX));
            Bukkit.getScheduler().runTaskLater(gameEngine, this::closeInventories, 100);

            Bukkit.getScheduler().runTaskLater(gameEngine, () -> broadcast(Sound.FIREWORK_LAUNCH), 10);
            Bukkit.getScheduler().runTaskLater(gameEngine, () -> broadcast(Sound.FIREWORK_LARGE_BLAST), 20);
            Bukkit.getScheduler().runTaskLater(gameEngine, () -> broadcast(Sound.FIREWORK_TWINKLE), 25);
            return;
        }

        if (canPlay.equals(getPlayerA())) {
            getPlayerB().setCanPlay(true);

            Player playerB = getPlayerB().getPlayer();
            playerB.playSound(playerB.getLocation(), Sound.VILLAGER_YES, 1, 1);
        } else {
            getPlayerA().setCanPlay(true);

            Player playerA = getPlayerA().getPlayer();
            playerA.playSound(playerA.getLocation(), Sound.VILLAGER_YES, 1, 1);
        }
    }

    public TicTacToeWin checkWin() {
        List<Integer> playerABoard = getPlayerA().getBoard();
        List<Integer> playerBBoard = getPlayerB().getBoard();

        int[][] winPatterns = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8}, // Rows
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, // Columns
                {0, 4, 8}, {2, 4, 6} // Diagonals
        };

        for (int[] pattern : winPatterns) {
            int slot1 = pattern[0];
            int slot2 = pattern[1];
            int slot3 = pattern[2];

            if (playerABoard.contains(slot1) && playerABoard.contains(slot2) && playerABoard.contains(slot3)) {
                return new TicTacToeWin(getPlayerA(), Arrays.asList(slot1, slot2, slot3), true);
            }

            if (playerBBoard.contains(slot1) && playerBBoard.contains(slot2) && playerBBoard.contains(slot3)) {
                return new TicTacToeWin(getPlayerB(), Arrays.asList(slot1, slot2, slot3), false);
            }
        }

        return null; // No win
    }
}
