package fr.akiramc.uhc.minigame.match;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.uhc.GameEngine;
import lombok.Getter;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@Getter
public abstract class Match {
    private final GameEngine gameEngine;

    private final MatchPlayer playerA;
    private final MatchPlayer playerB;
    private boolean finished = false;

    public Match(GameEngine gameEngine, Player playerA, Player playerB) {
        this.gameEngine = gameEngine;
        this.playerA = new MatchPlayer(gameEngine, playerA);
        this.playerB = new MatchPlayer(gameEngine, playerB);
    }

    public abstract MatchType getDuelType();

    public abstract Menu getMenu();

    public MatchPlayer fromPlayer(Player player) {
        if (playerA.getPlayer().equals(player)) {
            return playerA;
        } else if (playerB.getPlayer().equals(player)) {
            return playerB;
        }
        return null;
    }

    public MatchPlayer getCanPlay() {
        if (playerA.isCanPlay()) {
            return playerA;
        } else if (playerB.isCanPlay()) {
            return playerB;
        }
        return null;
    }

    public List<Integer> getAllTakenSpots() {
        List<Integer> allTakenSpots = new ArrayList<>();

        allTakenSpots.addAll(getPlayerA().getBoard());
        allTakenSpots.addAll(getPlayerB().getBoard());

        return allTakenSpots;
    }

    public void broadcast(String message) {
        Player playerA = getPlayerA().getPlayer();
        Player playerB = getPlayerB().getPlayer();

        if (playerA != null) {
            playerA.sendMessage(message);
        }

        if (playerB != null) {
            playerB.sendMessage(message);
        }
    }

    public void broadcast(Sound sound) {
        Player playerA = getPlayerA().getPlayer();
        Player playerB = getPlayerB().getPlayer();

        if (playerA != null) {
            playerA.playSound(playerA.getLocation(), sound, 1, 1);
        }

        if (playerB != null) {
            playerB.playSound(playerB.getLocation(), sound, 1, 1);
        }
    }

    public void closeInventories() {
        closeInventories(true);
    }

    public void closeInventories(boolean end) {
        if (end) {
            finished = true;
        }

        Player playerA = getPlayerA().getPlayer();
        Player playerB = getPlayerB().getPlayer();

        if (playerA != null) {
            playerA.closeInventory();
        }

        if (playerB != null) {
            playerB.closeInventory();
        }
    }

    public void start(Player playerA, Player playerB) {
        getPlayerA().getPlayer().closeInventory();
        getPlayerB().getPlayer().closeInventory();
        this.playerA.setCanPlay(true);

        Menu menu = this.getMenu();
        this.closeInventories(false);

        BukkitAPI.getMenuHandler().openMenu(playerA, menu);
        BukkitAPI.getMenuHandler().openMenu(playerB, menu);
    }

    public MatchPlayer getOtherPlayer(MatchPlayer matchPlayer) {
        if (matchPlayer.equals(playerA)) {
            return playerB;
        } else if (matchPlayer.equals(playerB)) {
            return playerA;
        }
        return null;
    }
}
