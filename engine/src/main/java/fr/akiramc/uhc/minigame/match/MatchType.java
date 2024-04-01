package fr.akiramc.uhc.minigame.match;

import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.minigame.match.impl.connect4.Connect4Match;
import fr.akiramc.uhc.minigame.match.impl.rockpaperscissors.RockPaperScissorsMatch;
import fr.akiramc.uhc.minigame.match.impl.tictactoe.TicTacToeMatch;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Getter
@RequiredArgsConstructor
public enum MatchType {
    CONNECT_4(new ItemBuilder(Material.SKULL_ITEM)
            .setDurability(SkullType.PLAYER.ordinal())
            .setTexture(Heads.DICE.getBase())
            .toItemStack(), "Puissance 4", Connect4Match.class),


    TIC_TAC_TOE(new ItemBuilder(Material.SKULL_ITEM)
            .setDurability(SkullType.PLAYER.ordinal())
            .setTexture(Heads.QUARTZ_X.getBase())
            .toItemStack(), "Morpion", TicTacToeMatch.class),

    ROCK_PAPER_SCISSORS(new ItemStack(Material.SHEARS), "Pierre Feuille Ciseaux", RockPaperScissorsMatch.class);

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
