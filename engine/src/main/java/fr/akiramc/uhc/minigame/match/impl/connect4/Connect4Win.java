package fr.akiramc.uhc.minigame.match.impl.connect4;

import fr.akiramc.uhc.minigame.match.MatchPlayer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Getter
@RequiredArgsConstructor
public class Connect4Win {
    private final MatchPlayer winner;
    private final List<Integer> winSpots;
    private final boolean playerA;
}
