package fr.akiramc.uhc.poll.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.poll.Poll;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class PollVoteMenu extends Menu {
    private final GameEngine gameEngine;

    private final Poll poll;

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public String getTitle(Player player) {
        return "Sondage " + poll.getId();
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[]{1, 2, 3, 10, 12, 19, 20, 21}) {
            buttons.put(i, new GlassButton(5));
        }

        for (int i : new int[]{5, 6, 7, 14, 16, 23, 24, 25}) {
            buttons.put(i, new GlassButton(14));
        }

        buttons.put(11, new ValidateButton());
        buttons.put(15, new CancelButton());

        buttons.put(13, new InformationButton());

        return buttons;
    }

    private class ValidateButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.VALIDATE.createItemStack(player)).setName("§a§l✔").setLore(
                    "§7Permet de valider votre §achoix§7.",
                    " ",
                    "§6§l» §eCliquez-ici pour accépter"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            player.closeInventory();
            Bukkit.dispatchCommand(player, "poll vote true");
        }
    }

    private class CancelButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.RED_FORWARD.createItemStack(player)).setName("§c§l✗").setLore(
                    "§7Permet d'§cannuler§7 votre hoix.",
                    " ",
                    "§6§l» §eCliquez-ici pour refuser"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            player.closeInventory();
            Bukkit.dispatchCommand(player, "poll vote false");
        }
    }

    private class InformationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            Map<UUID, Boolean> voters = poll.getVoters();
            boolean hasVoted = voters.containsKey(player.getUniqueId());

            lore.add(" ");
            lore.add("§6┃ §f§lInformations:");
            lore.add(" §e▪ §fAuteur: §e" + gameEngine.getProfileHandler().getProfile(poll.getAuthor()).getName());
            lore.add(" §a▪ §fDate: §a" + TimeUtil.formatDate(poll.getCreatedAt()));
            lore.add(" §6▪ §fStatus : " + (poll.isActive() ? "§a§l✔" : "§c§l✗"));
            lore.add(" ");
            lore.add("§6┃ §f§lSondage:");
            lore.add(" §e▪ §fQuestion: §e" + poll.getQuestion());
            lore.add(" §6▪ §fVote: §b" + (!hasVoted ? "§6§l?" : (voters.get(player.getUniqueId()) ? "§a§l✔" : "§c§l✗")));
            lore.add(" ");

            if (!hasVoted) {
                lore.add(CC.CLICK_ME);
            } else {
                lore.add("§4§l» §cCliquez-ici pour y accéder");
            }

            return new ItemBuilder(Material.NAME_TAG)
                    .setName("§6" + poll.getId())
                    .setLore(lore)
                    .hideItemFlags()
                    .toItemStack();
        }
    }
}