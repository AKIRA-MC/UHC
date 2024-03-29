package fr.akiramc.uhc.minigame.match.impl.rockpaperscissors;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.minigame.match.MatchPlayer;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class RockPaperScissorsMenu extends GlassMenu {
    private final GameEngine gameEngine;

    private final RockPaperScissorsMatch rockPaperScissorsMatch;
    private boolean broadcasted = false;

    @Override
    public String getTitle(Player player) {
        return "Pierre Feuille Ciseaux";
    }

    @Override
    public int getGlassColor() {
        return 7;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (rockPaperScissorsMatch.getState() == RockPaperScissorsState.SELECTING) {
            buttons.put(4, new DisplayButton(new ItemBuilder(Material.WATCH).setAmount(rockPaperScissorsMatch.getTimeLeft()).setLore(
                    "§fIl reste un total de §e" + rockPaperScissorsMatch.getTimeLeft() + " §fsecondes",
                    "§favant la fin de la sélection."
            ).setName("§e§lTemps restant").toItemStack()));

            buttons.put(12, new SelectorButton(RockPaperScissorsType.SCISSORS));
            buttons.put(13, new SelectorButton(RockPaperScissorsType.PAPER));
            buttons.put(14, new SelectorButton(RockPaperScissorsType.ROCK));

            buttons.put(22, new QuitButton());
        }

        if (rockPaperScissorsMatch.getState() == RockPaperScissorsState.RESULT) {
            for (int i = 0; i < 27; i++) {
                buttons.put(i, new GlassButton(7));
            }

            MatchPlayer matchPlayer = rockPaperScissorsMatch.fromPlayer(player);
            MatchPlayer otherPlayer = rockPaperScissorsMatch.getOtherPlayer(matchPlayer);
            buttons.put(10, new HeadButton(matchPlayer));
            buttons.put(16, new HeadButton(otherPlayer));

            buttons.put(11, new ChoiceButton(matchPlayer));
            buttons.put(15, new ChoiceButton(otherPlayer));

            MatchPlayer winner = rockPaperScissorsMatch.getWinner();
            buttons.put(13, new WinnerButton(winner));

            if (!broadcasted) {
                Bukkit.getScheduler().runTaskLater(gameEngine.getPlugin(), rockPaperScissorsMatch::closeInventories, 100);
                Bukkit.getScheduler().runTaskLater(gameEngine.getPlugin(), () -> rockPaperScissorsMatch.broadcast(Sound.FIREWORK_LAUNCH), 10);
                Bukkit.getScheduler().runTaskLater(gameEngine.getPlugin(), () -> rockPaperScissorsMatch.broadcast(Sound.FIREWORK_LARGE_BLAST), 20);
                Bukkit.getScheduler().runTaskLater(gameEngine.getPlugin(), () -> rockPaperScissorsMatch.broadcast(Sound.FIREWORK_TWINKLE), 25);

                broadcasted = true;
            }
        }

        return buttons;
    }

    public class QuitButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lQuitter").setLore(
                    "§7Permet de §cquitter§7 la partie",
                    "§7si vous ne voulez plus jouer.",
                    " ",
                    "§f§l» §eCliquez pour quitter la partie."
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            player.closeInventory();
        }
    }

    @RequiredArgsConstructor
    private class SelectorButton extends Button {
        private final RockPaperScissorsType type;

        @Override
        public ItemStack getItem(Player player) {
            MatchPlayer matchPlayer = rockPaperScissorsMatch.fromPlayer(player);
            ItemBuilder builder = new ItemBuilder(type.getMaterial()).setName("§e§l" + type.getName()).setLore(
                    "§fSélectionne l'objet §e" + type.getName() + "§f.",
                    " "
            );

            if (type.equals(matchPlayer.getType())) {
                builder.setAmount(1);
                builder.addEnchant(Enchantment.DURABILITY, 1);
                builder.hideItemFlags();
                builder.addLoreLine("§f§l» §eCliquez-ici pour sélectionner.");
            } else {
                builder.setAmount(0);
                builder.addLoreLine("§f§l» §eCliquez-ici pour sélectionner.");
            }

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            MatchPlayer matchPlayer = rockPaperScissorsMatch.fromPlayer(player);
            matchPlayer.setType(type);

            player.playSound(player.getLocation(), Sound.CLICK, 1f, 1f);
        }
    }

    @RequiredArgsConstructor
    private class HeadButton extends Button {
        private final MatchPlayer matchPlayer;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability((short) 3).setSkullOwner(matchPlayer.getProfile().getName())
                    .setName("§e" + matchPlayer.getPlayer().getName()).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class ChoiceButton extends Button {
        private final MatchPlayer matchPlayer;

        @Override
        public ItemStack getItem(Player player) {
            if (matchPlayer.getType() == null) {
                return new ItemStack(Material.AIR);
            }

            return new ItemBuilder(matchPlayer.getType().getMaterial()).setName("§e" + matchPlayer.getType().getName()).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class WinnerButton extends Button {
        private final MatchPlayer winner;

        @Override
        public ItemStack getItem(Player player) {
            if (winner == null) {
                return new ItemBuilder(Heads.DICE.createItemStack(player)).setName("§aÉgalité").toItemStack();
            }

            return new ItemBuilder(winner.getType().getMaterial()).setName("§a§lVictoire de " + winner.getProfile().getName()).setLore(
                    "§fLe joueur §e" + winner.getProfile().getName() + " §fa gagné le",
                    "§fduel avec l'objet §e" + winner.getType().getName() + "§f."
            ).toItemStack();
        }
    }
}
