package fr.akiramc.uhc.minigame.match;

import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.minigame.match.impl.connect4.Connect4Match;
import fr.akiramc.uhc.minigame.match.impl.rockpaperscissors.RockPaperScissorsMatch;
import fr.akiramc.uhc.minigame.match.impl.tictactoe.TicTacToeMatch;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Getter
@RequiredArgsConstructor
public enum MatchType {
    CONNECT_4(Heads.DICE, "Puissance 4", Connect4Match.class),
    TIC_TAC_TOE(Heads.QUARTZ_X, "Morpion", TicTacToeMatch.class),
    ROCK_PAPER_SCISSORS(new ItemStack(Material.SHEARS), "Pierre Feuille Ciseaux", RockPaperScissorsMatch.class);

    private final Object object;
    private final String name;
    private final Class<? extends Match> clazz;

    public ItemStack getItemStack(Player player) {
        if (object instanceof Heads head) {
            return head.createItemStack(player);
        } else if (object instanceof ItemStack itemStack) {
            return itemStack;
        }
        return null;
    }

    public Match createMatch(GameEngine gameEngine, Player player, Player target) {
        try {
            return clazz.getConstructor(GameEngine.class, Player.class, Player.class).newInstance(gameEngine, player, target);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
