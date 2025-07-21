package fr.akiramc.uhc.poll.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.poll.Poll;
import fr.akiramc.uhc.poll.PollHandler;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class PollViewMenu extends SmallPaginatedMenu {
    private final GameEngine gameEngine;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Liste de sondages";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        PollHandler pollHandler = gameEngine.getPollHandler();
        Collection<Poll> polls = pollHandler.getPolls();
        Poll activePoll = pollHandler.getActivePoll();

        if (polls.isEmpty()) {
            return buttons;
        }

        if (polls.size() == 1 && activePoll != null) {
            return buttons;
        }

        polls.stream().filter(poll -> !poll.isActive())
                .sorted(Comparator.comparingLong(Poll::getCreatedAt))
                .forEach(poll -> buttons.put(buttons.size(), new PollInfoButton(poll)));

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        PollHandler pollHandler = gameEngine.getPollHandler();
        Poll activePoll = pollHandler.getActivePoll();

        if (activePoll != null) {
            buttons.put(4, new PollActiveButton(activePoll));
        } else {
            buttons.put(4, new PollEmptyButton());
        }

        return buttons;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    private class PollEmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lAucun Sondage").setLore(
                    "§7Il n'y a aucun sondage",
                    "§7à afficher"
            ).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class PollActiveButton extends Button {

        private final Poll poll;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            Map<UUID, Boolean> voters = poll.getVoters();
            boolean hasVoted = voters.containsKey(player.getUniqueId());

            lore.add(" ");
            lore.add("§6┃ §f§lInformations:");
            lore.add(" §e▪ §fAuteur: §e" + gameEngine.getProfileHandler().getProfile(poll.getAuthor()).getName());
            lore.add(" §a▪ §fDate: §a" + TimeUtil.formatDate(poll.getCreatedAt()));
            lore.add(" §b▪ §fDurée: §b" + TimeUtil.niceTime(poll.getTimeStamp()));
            lore.add(" §6▪ §fStatus : " + (poll.isActive() ? "§a§l✔" : "§c§l✗"));
            lore.add(" ");
            lore.add("§6┃ §f§lSondage:");
            lore.add(" §e▪ §fQuestion: §e" + poll.getQuestion());
            lore.add(" §6▪ §fVote: §b" + (!hasVoted ? "§6§l?" : (voters.get(player.getUniqueId()) ? "§a§l✔" : "§c§l✗")));
            lore.add(" ");

            if (!hasVoted) {
                lore.add(CC.CLICK_ME);
            } else {
                lore.add("§4§l» §c§mCliquez-ici pour y accéder");
            }

            return new ItemBuilder(Material.NAME_TAG)
                    .setName("§6" + poll.getId())
                    .setLore(lore)
                    .hideItemFlags()
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Map<UUID, Boolean> voters = poll.getVoters();
            if (voters.containsKey(player.getUniqueId())) {
                Button.playFail(player);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new PollVoteMenu(gameEngine, poll));
        }
    }

    @RequiredArgsConstructor
    private class PollInfoButton extends Button {

        private final Poll poll;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            Map<UUID, Boolean> voters = poll.getVoters();

            lore.add(" ");
            lore.add("§6┃ §f§lInformations:");
            lore.add(" §e▪ §fAuteur: §e" + gameEngine.getProfileHandler().getProfile(poll.getAuthor()).getName());
            lore.add(" §a▪ §fDate: §a" + TimeUtil.formatDate(poll.getCreatedAt()));
            lore.add(" §b▪ §fDurée: §b" + TimeUtil.niceTime(poll.getBaseTime()));
            lore.add(" §6▪ §fStatus : " + (poll.isActive() ? "§a§l✔" : "§c§l✗"));
            lore.add(" §6▪ §fStop : " + (poll.isForcedStop() ? "§a§l✔" : "§c§l✗"));
            lore.add(" ");
            lore.add("§6┃ §f§lSondage:");
            lore.add(" §e▪ §fQuestion: §e" + poll.getQuestion());
            lore.add(" §6▪ §fVote: §b" + (!voters.containsKey(player.getUniqueId()) ? "§6§l?" : (voters.get(player.getUniqueId()) ? "§a§l✔" : "§c§l✗"))
                    + " §8(§a§l" + poll.getYes() + "§8) (§c§l" + poll.getNo() + "§8)");
            lore.add(" ");
            lore.add("§4§l» §c§mCliquez-ici pour y accéder");

            return new ItemBuilder(Heads.RED_DYE.createItemStack(player))
                    .setName("§6" + poll.getId())
                    .setLore(lore)
                    .hideItemFlags()
                    .toItemStack();
        }
    }
}
