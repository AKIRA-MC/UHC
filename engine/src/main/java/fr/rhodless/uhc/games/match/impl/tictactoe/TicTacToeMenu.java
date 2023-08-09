package fr.rhodless.uhc.games.match.impl.tictactoe;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.games.match.MatchPlayer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@RequiredArgsConstructor
public class TicTacToeMenu extends Menu {
    public static final List<Integer> RESERVED_SLOTS = Arrays.asList(12, 13, 14, 21, 22, 23, 30, 31, 32);
    private final TicTacToeMatch ticTacToeMatch;
    private boolean broadcast = false;

    @Override
    public String getTitle(Player paramPlayer) {
        return "Morpion";
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public Map<Integer, Button> getButtons(Player paramPlayer) {
        Map<Integer, Button> buttons = new HashMap<>();

        boolean canPlay = ticTacToeMatch.fromPlayer(paramPlayer).isCanPlay();
        boolean win = ticTacToeMatch.getTicTacToeWin() != null;
        MatchPlayer canPlayMatchPlayer = ticTacToeMatch.getCanPlay();

        for (int i = 0; i < 45; i++) {
            if (RESERVED_SLOTS.contains(i)) {
                continue;
            }

            buttons.put(i, Button.placeholder(Material.STAINED_GLASS_PANE, (byte) 7));
        }

        if (win) {
            TicTacToeWin ticTacToeWin = ticTacToeMatch.getTicTacToeWin();

            for (Integer winSpot : ticTacToeWin.getWinSpots()) {
                buttons.put(gameSlotToMenuSlot(winSpot), new WinButton(ticTacToeWin));
            }

            return buttons;
        }

        buttons.put(25, new QuitButton());
        buttons.put(19, new HeadButton(Material.SKULL_ITEM, 1, 3, canPlayMatchPlayer.getProfile().getName()));

        for (Integer reservedSlot : RESERVED_SLOTS) {
            int slot = menuSlotToGameSlot(reservedSlot);
            if (slot == -1) {
                continue;
            }

            buttons.put(reservedSlot, new DisplayButton(new ItemStack(Material.STAINED_GLASS_PANE, 1, (byte) (canPlay ? 5 : 14)), null));
        }

        for (Integer integer : ticTacToeMatch.getPlayerA().getBoard()) {
            int slot = gameSlotToMenuSlot(integer);
            if (slot == -1) {
                continue;
            }

            buttons.put(slot, new DisplayButton(Heads.OAK_WOOD_O.toItemStack(), ticTacToeMatch.getPlayerA()));
        }

        for (Integer integer : ticTacToeMatch.getPlayerB().getBoard()) {
            int slot = gameSlotToMenuSlot(integer);
            if (slot == -1) {
                continue;
            }

            buttons.put(slot, new DisplayButton(Heads.OAK_WOOD_X.toItemStack(), ticTacToeMatch.getPlayerB()));
        }

        for (Integer reservedSlot : RESERVED_SLOTS) {
            if (buttons.get(reservedSlot).getItem(paramPlayer).getType() == Material.STAINED_GLASS_PANE) {
                return buttons;
            }
        }

        if (!broadcast) {
            broadcast = true;

            ticTacToeMatch.broadcast(Sound.EXPLODE);
            ticTacToeMatch.broadcast(CC.prefix("§fLa partie est terminée. Il n'y a §caucun §fgagnant."));
            Bukkit.getScheduler().runTaskLater(GameAPI.getPlugin(), ticTacToeMatch::closeInventories, 20);
        }

        return buttons;
    }

    private Integer gameSlotToMenuSlot(int number) {
        return switch (number) {
            case 0 -> 12;
            case 1 -> 13;
            case 2 -> 14;
            case 3 -> 21;
            case 4 -> 22;
            case 5 -> 23;
            case 6 -> 30;
            case 7 -> 31;
            case 8 -> 32;
            default -> -1;
        };
    }

    public int menuSlotToGameSlot(int number) {
        switch (number) {
            case 12:
                return 0;
            case 13:
                return 1;
            case 14:
                return 2;
            case 21:
                return 3;
            case 22:
                return 4;
            case 23:
                return 5;
            case 30:
                return 6;
            case 31:
                return 7;
            case 32:
                return 8;
            default:
                return -1;
        }
    }

    @Override
    public void onClose(Player player) {
        if (ticTacToeMatch.isFinished()) {
            return;
        }

        ticTacToeMatch.closeInventories();
        if (ticTacToeMatch.getTicTacToeWin() == null) {
            ticTacToeMatch.broadcast(CC.error("§4" + player.getName() + " §fa quitté la partie mettant fin à celle-ci."));
        }
    }

    public static class QuitButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lQuitter").setLore(
                    "§fPermet de §cquitter§f la partie",
                    "§fsi vous ne voulez plus jouer.",
                    " ",
                    "§6§l» §eCliquez pour quitter la partie."
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            player.closeInventory();
        }
    }

    @RequiredArgsConstructor
    public class HeadButton extends Button {
        private final Material material;
        private final int amount;
        private final int data;
        private final String skullOwner;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(material).setAmount(amount).setDurability((short) data).setName(" ");

            builder.setSkullOwner(skullOwner);
            builder.setName("§e§l" + skullOwner);
            builder.setLore(
                    "§fC'est au tour de §e" + skullOwner + " §fde",
                    "§fjouer.",
                    " ",
                    "§6§l» §eCliquez sur une colonne pour jouer."
            );

            return builder.toItemStack();
        }
    }

    @RequiredArgsConstructor
    public class WinButton extends Button {
        private final TicTacToeWin ticTacToeWin;

        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.WOOL).setDurability((short) (ticTacToeWin.isPlayerA() ? 14 : 11)).setName("§e§lGagnant")
                    .setLore("§fLe gagnant est §e" + ticTacToeWin.getWinner().getProfile().getName()).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags().toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class DisplayButton extends Button {
        private final ItemStack itemStack;
        private final MatchPlayer matchPlayer;

        @Override
        public ItemStack getItem(Player p0) {
            if (itemStack.getType() == Material.SKULL_ITEM) {
                return new ItemBuilder(itemStack).setName("§e" + matchPlayer.getProfile().getName()).toItemStack();
            }

            return new ItemBuilder(itemStack).setName("§e§lCase").setLore(
                    "§fCliquez sur une case pour §ajouer§f.",
                    " ",
                    "§6§l» §eCliquez sur cette case pour jouer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            List<Integer> playerABoard = ticTacToeMatch.getPlayerA().getBoard();
            List<Integer> playerBBoard = ticTacToeMatch.getPlayerB().getBoard();
            MatchPlayer matchPlayer = ticTacToeMatch.fromPlayer(player);
            int ticTacToeSlot = menuSlotToGameSlot(slot);

            if (!RESERVED_SLOTS.contains(slot)) {
                return;
            }

            if (!matchPlayer.isCanPlay()) {
                Button.playFail(player);
                return;
            }

            if (playerABoard.contains(ticTacToeSlot) || playerBBoard.contains(ticTacToeSlot)) {
                Button.playFail(player);
                return;
            }

            matchPlayer.getBoard().add(ticTacToeSlot);
            player.playSound(player.getLocation(), Sound.LEVEL_UP, 2f, 2f);
            ticTacToeMatch.handleNextTurn();
        }
    }
}
