package fr.rhodless.uhc.games.match;

import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.uhc.games.match.impl.connect4.Connect4Match;
import fr.rhodless.uhc.games.match.impl.rockpaperscissors.RockPaperScissorsMatch;
import fr.rhodless.uhc.games.match.impl.tictactoe.TicTacToeMatch;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Getter
@RequiredArgsConstructor
public enum MatchType {
    CONNECT_4(Heads.DICE.toItemStack(), "Puissance 4", Connect4Match.class),
    TIC_TAC_TOE(Heads.QUARTZ_X.toItemStack(), "Morpion", TicTacToeMatch.class),
    ROCK_PAPER_SCISSORS(new ItemStack(Material.SHEARS), "Pierre Feuille Ciseaux", RockPaperScissorsMatch.class),

    ;

    private final ItemStack itemStack;
    private final String name;
    private final Class<? extends Match> clazz;

    public Match createMatch(Player player, Player target) {
        try {
            return clazz.getConstructor(Player.class, Player.class).newInstance(player, target);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
