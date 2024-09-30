package fr.akiramc.uhc.minigame.match.impl.connect4;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.minigame.match.Match;
import fr.akiramc.uhc.minigame.match.MatchPlayer;
import fr.akiramc.uhc.minigame.match.MatchType;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class Connect4Match extends Match {
    private final GameEngine gameEngine;

    private final Connect4Menu menu;
    private Connect4Win connect4Win = null;
    private List<Integer> currentWinSpots = new ArrayList<>();
    private int winningPlayer;

    public Connect4Match(GameEngine gameEngine, Player playerA, Player playerB) {
        super(gameEngine, playerA, playerB);
        this.gameEngine = gameEngine;

        this.menu = new Connect4Menu(gameEngine, this);
    }

    @Override
    public MatchType getDuelType() {
        return MatchType.CONNECT_4;
    }

    @Override
    public Menu getMenu() {
        return menu;
    }

    public boolean isColumnFull(int column) {
        List<Integer> allTakenSpots = getAllTakenSpots();
        return allTakenSpots.contains(column);
    }

    public int getFreeColumnSpot(int column) {
        List<Integer> allTakenSpots = getAllTakenSpots();

        for (int i = 4; i >= 0; i--) {
            int slot = column + (i * 9);

            if (!allTakenSpots.contains(slot)) {
                return slot;
            }
        }

        return -1;
    }

    public void handleNextTurn() {
        MatchPlayer canPlay = getCanPlay();
        canPlay.setCanPlay(false);

        Connect4Win matchPlayerWinner = checkWin();
        if (matchPlayerWinner != null) {
            this.connect4Win = matchPlayerWinner;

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

    public Connect4Win checkWin() {
        int[][] playerAGrid = new int[5][9];
        // Remplissage du tableau grid avec les valeurs de playerA
        for (Integer spot : this.getPlayerA().getBoard()) {
            int row = spot / 9;
            int col = spot % 9;
            playerAGrid[row][col] = 1; // 1 représente les coups de playerA
        }

        int[][] playerBGrid = new int[5][9];
        // Remplissage du tableau grid avec les valeurs de playerB
        for (Integer spot : this.getPlayerB().getBoard()) {
            int row = spot / 9;
            int col = spot % 9;
            playerBGrid[row][col] = 2; // 2 représente les coups de playerB
        }

        List<Integer> winSpots = null;

        if (checkWinOnGrid(playerAGrid)) {
            winSpots = new ArrayList<>(currentWinSpots);
        } else if (checkWinOnGrid(playerBGrid)) {
            winSpots = new ArrayList<>(currentWinSpots);
        }

        if (winSpots != null) {
            MatchPlayer winner = (winningPlayer == 1) ? getPlayerA() : getPlayerB();
            boolean playerAWin = (winningPlayer == 1);
            return new Connect4Win(winner, winSpots, playerAWin);
        }

        return null;
    }

    private boolean checkWinOnGrid(int[][] grid) {
        // Vérification des victoires horizontales
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 6; col++) {
                int current = grid[row][col];
                if (current != 0 &&
                        current == grid[row][col + 1] &&
                        current == grid[row][col + 2] &&
                        current == grid[row][col + 3]) {
                    currentWinSpots.clear();
                    currentWinSpots.add(row * 9 + col);
                    currentWinSpots.add(row * 9 + col + 1);
                    currentWinSpots.add(row * 9 + col + 2);
                    currentWinSpots.add(row * 9 + col + 3);
                    winningPlayer = current;
                    return true; // Victoire horizontale
                }
            }
        }

        // Vérification des victoires verticales
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 9; col++) {
                int current = grid[row][col];
                if (current != 0 &&
                        current == grid[row + 1][col] &&
                        current == grid[row + 2][col] &&
                        current == grid[row + 3][col]) {
                    currentWinSpots.clear();
                    currentWinSpots.add(row * 9 + col);
                    currentWinSpots.add((row + 1) * 9 + col);
                    currentWinSpots.add((row + 2) * 9 + col);
                    currentWinSpots.add((row + 3) * 9 + col);
                    winningPlayer = current;
                    return true; // Victoire verticale
                }
            }
        }

        // Vérification des victoires diagonales (de haut en bas)
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 6; col++) {
                int current = grid[row][col];
                if (current != 0 &&
                        current == grid[row + 1][col + 1] &&
                        current == grid[row + 2][col + 2] &&
                        current == grid[row + 3][col + 3]) {
                    currentWinSpots.clear();
                    currentWinSpots.add(row * 9 + col);
                    currentWinSpots.add((row + 1) * 9 + col + 1);
                    currentWinSpots.add((row + 2) * 9 + col + 2);
                    currentWinSpots.add((row + 3) * 9 + col + 3);
                    winningPlayer = current;
                    return true; // Victoire diagonale (de haut en bas)
                }
            }
        }

        // Vérification des victoires diagonales (de bas en haut)
        for (int row = 3; row < 5; row++) {
            for (int col = 0; col < 6; col++) {
                int current = grid[row][col];
                if (current != 0 &&
                        current == grid[row - 1][col + 1] &&
                        current == grid[row - 2][col + 2] &&
                        current == grid[row - 3][col + 3]) {
                    currentWinSpots.clear();
                    currentWinSpots.add(row * 9 + col);
                    currentWinSpots.add((row - 1) * 9 + col + 1);
                    currentWinSpots.add((row - 2) * 9 + col + 2);
                    currentWinSpots.add((row - 3) * 9 + col + 3);
                    winningPlayer = current;
                    return true; // Victoire diagonale (de bas en haut)
                }
            }
        }

        return false;
    }
}
