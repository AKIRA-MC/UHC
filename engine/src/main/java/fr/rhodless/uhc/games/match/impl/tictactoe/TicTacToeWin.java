package fr.rhodless.uhc.games.match.impl.tictactoe;

import fr.rhodless.uhc.games.match.MatchPlayer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Getter
@RequiredArgsConstructor
public class TicTacToeWin {
    private final MatchPlayer winner;
    private final List<Integer> winSpots;
    private final boolean playerA;
}
