package fr.akiramc.uhc.minigame.match.impl.rockpaperscissors;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;

@Getter
@RequiredArgsConstructor
public enum RockPaperScissorsType {
    ROCK(Material.COBBLESTONE, "Pierre", new AbstractRockPaperScissors() {
        @Override
        public RockPaperScissorsType getDraw() {
            return ROCK;
        }

        @Override
        public RockPaperScissorsType getWin() {
            return SCISSORS;
        }

        @Override
        public RockPaperScissorsType getLose() {
            return PAPER;
        }
    }),
    PAPER(Material.PAPER, "Feuille", new AbstractRockPaperScissors() {
        @Override
        public RockPaperScissorsType getDraw() {
            return PAPER;
        }

        @Override
        public RockPaperScissorsType getWin() {
            return ROCK;
        }

        @Override
        public RockPaperScissorsType getLose() {
            return SCISSORS;
        }
    }),
    SCISSORS(Material.SHEARS, "Ciseaux", new AbstractRockPaperScissors() {
        @Override
        public RockPaperScissorsType getDraw() {
            return SCISSORS;
        }

        @Override
        public RockPaperScissorsType getWin() {
            return PAPER;
        }

        @Override
        public RockPaperScissorsType getLose() {
            return ROCK;
        }
    });

    private final Material material;
    private final String name;
    private final AbstractRockPaperScissors abstractRockPaperScissors;
}
