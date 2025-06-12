package fr.akiramc.uhc.minigame.match.impl.connect4;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.minigame.match.MatchPlayer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@RequiredArgsConstructor
public class Connect4Menu extends Menu {
    private final GameEngine gameEngine;

    private final Connect4Match connect4Match;
    private boolean broadcast = false;

    @Override
    public String getTitle(Player player) {
        return "Puissance 4";
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        boolean canPlay = connect4Match.fromPlayer(player).isCanPlay();
        boolean win = connect4Match.getConnect4Win() != null;
        MatchPlayer canPlayMatchPlayer = connect4Match.getCanPlay();
        for (int i = 0; i < 45; i++) {
            buttons.put(i, Button.placeholder(Material.STAINED_GLASS_PANE, (byte) 7));
        }

        if (win) {
            Connect4Win connect4Win = connect4Match.getConnect4Win();
            for (Integer winSpot : connect4Win.getWinSpots()) {
                if (winSpot == -1L) {
                    continue;
                }

                buttons.put(winSpot, new WinButton(connect4Win));
            }

            for (int i = 45; i < 54; i++) {
                int data = connect4Win.isPlayerA() ? 14 : 11;

                buttons.put(i, Button.placeholder(Material.STAINED_GLASS_PANE, (byte) data));
            }

            return buttons;
        }

        List<Integer> allTakenSpots = connect4Match.getAllTakenSpots();
        for (Integer integer : connect4Match.getPlayerA().getBoard()) {
            if (integer == -1) {
                continue;
            }

            buttons.put(integer, Button.placeholder(Material.WOOL, (byte) 14, "§e" + connect4Match.getPlayerA().getProfile().getName()));
        }

        for (Integer integer : connect4Match.getPlayerB().getBoard()) {
            if (integer == -1) {
                continue;
            }

            buttons.put(integer, Button.placeholder(Material.WOOL, (byte) 11, "§e" + connect4Match.getPlayerB().getProfile().getName()));
        }

        int column = 0;
        for (int i = 45; i < 54; i++) {
            column++;
            boolean columnFull = allTakenSpots.contains(column);

            buttons.put(i, new DisplayButton(Material.STAINED_GLASS_PANE, 1, (byte) (canPlay ? (columnFull ? 4 : 5) : 14)));
        }

        buttons.put(49, new DisplayButton(Material.SKULL_ITEM, 1, SkullType.PLAYER.ordinal(), canPlayMatchPlayer.getProfile().getName()));

        for (int i = 0; i < 45; i++) {
            if (buttons.get(i).getItem(player).getType() == Material.STAINED_GLASS_PANE) {
                return buttons;
            }
        }

        if (!broadcast) {
            broadcast = true;

            connect4Match.broadcast(Sound.EXPLODE);
            connect4Match.broadcast(CC.prefix("§fLa partie est terminée. Il n'y a §caucun §fgagnant.", CC.UHC_PREFIX));
            Bukkit.getScheduler().runTaskLater(gameEngine, connect4Match::closeInventories, 20);
        }

        return buttons;
    }

    @Override
    public void onClose(Player player) {
        if (connect4Match.isFinished()) {
            return;
        }

        connect4Match.closeInventories();
        if (connect4Match.getConnect4Win() == null) {
            connect4Match.broadcast(CC.prefix("§c§4" + player.getName() + " §fa quitté la partie mettant fin à celle-ci.", CC.UHC_PREFIX));
        }
    }

    @RequiredArgsConstructor
    public class WinButton extends Button {
        private final Connect4Win connect4Win;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.WOOL).setDurability((short) (connect4Win.isPlayerA() ? 14 : 11))
                    .setName("§e§lGagnant")
                    .setLore("§fLe gagnant est §e" + connect4Win.getWinner().getProfile().getName())
                    .addEnchant(Enchantment.DURABILITY, 1)
                    .hideItemFlags()
                    .toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class DisplayButton extends Button {
        private final Material material;
        private final int amount;
        private final int data;
        private final String skullOwner;

        public DisplayButton(Material material, int amount, int data) {
            this.material = material;
            this.amount = amount;
            this.data = data;
            this.skullOwner = null;
        }

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(material).setAmount(amount).setDurability((short) data).setName(" ");

            if (skullOwner != null) {
                builder.setSkullOwner(skullOwner);
                builder.setName("§e§l" + skullOwner);
                builder.setLore(
                        "§fC'est au tour de §e" + skullOwner + " §fde",
                        "§fjouer.",
                        " ",
                        "§6§l» §eCliquez sur une colonne pour jouer."
                );
            } else {
                builder.setName("§e§lColonne");
                builder.setLore(
                        "§fCliquez sur une colonne pour §ajouer§f.",
                        " ",
                        "§6§l» §eCliquez sur cette colonne pour jouer"
                );
            }

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            MatchPlayer matchPlayer = connect4Match.fromPlayer(player);

            if (slot < 45) {
                return;
            }

            if (!matchPlayer.isCanPlay()) {
                Button.playFail(player);
                return;
            }

            int column = slot - 45;
            if (connect4Match.isColumnFull(column)) {
                Button.playFail(player);
                return;
            }

            int spot = connect4Match.getFreeColumnSpot(column);
            if (spot == -1) {
                Button.playFail(player);
                return;
            }

            matchPlayer.getBoard().add(spot);
            player.playSound(player.getLocation(), Sound.LEVEL_UP, 2f, 2f);
            connect4Match.handleNextTurn();
        }
    }
}
