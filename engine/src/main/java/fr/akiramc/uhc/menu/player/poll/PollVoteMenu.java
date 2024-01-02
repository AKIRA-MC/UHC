package fr.akiramc.uhc.menu.player.poll;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.poll.Poll;
import fr.akiramc.uhc.poll.PollHandler;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class PollVoteMenu extends Menu {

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
            return new ItemBuilder(Heads.VALIDATE.toItemStack()).setName("§a§l✔").setLore(
                    "§fPermet de valider votre §achoix§f.",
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
            return new ItemBuilder(Heads.RED_FORWARD.toItemStack()).setName("§c§l✗").setLore(
                    "§fPermet d'§cannuler§f votre §fchoix§f.",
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
            lore.add("§8┃ §7Informations :");
            lore.add(" §8» §7Autheur : §e" + GameAPI.getProfileHandler().getProfile(poll.getAuthor()).getName());
            lore.add(" §8» §7Date : §a" + TimeUtil.formatDate(poll.getCreatedAt()));
            lore.add(" §8» §7Status : " + (poll.isActive() ? "§a§l✔" : "§c§l✗"));
            lore.add(" ");
            lore.add("§8┃ §7Sondage :");
            lore.add(" §8» §7Question : §e" + poll.getQuestion());
            lore.add(" §8» §7Vote : §b" + (!hasVoted ? "§6§l?" : (voters.get(player.getUniqueId()) ? "§a§l✔" : "§c§l✗")));
            lore.add(" ");

            if(!hasVoted){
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