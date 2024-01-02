package fr.akiramc.uhc.menu.player.poll;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.poll.Poll;
import fr.akiramc.uhc.poll.PollHandler;
import fr.akiramc.uhc.utils.GlobalUtils;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class PollViewMenu extends SmallPaginatedMenu {
    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Sondages de la partie";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        PollHandler pollHandler = GameAPI.getPollHandler();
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

        PollHandler pollHandler = GameAPI.getPollHandler();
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

    private static class PollEmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucun Sondage").setLore(
                    "§cIl semblerait qu'il n'y ai aucun",
                    "§csondage à afficher"
            ).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private static class PollActiveButton extends Button {

        private final Poll poll;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            Map<UUID, Boolean> voters = poll.getVoters();
            boolean hasVoted = voters.containsKey(player.getUniqueId());

            lore.add(" ");
            lore.add("§8┃ §7Informations :");
            lore.add(" §8» §7Autheur : §e" + GameAPI.getProfileHandler().getProfile(poll.getAuthor()).getName());
            lore.add(" §8» §7Date : §a" + TimeUtil.formatDate(poll.getCreatedAt()));
            lore.add(" §8» §7Durée : §b" + TimeUtil.niceTime(poll.getTimeStamp()));
            lore.add(" §8» §7Status : " + (poll.isActive() ? "§a§l✔" : "§c§l✗"));
            lore.add(" ");
            lore.add("§8┃ §7Sondage :");
            lore.add(" §8» §7Question : §e" + poll.getQuestion());
            lore.add(" §8» §7Vote : §b" + (!hasVoted ? "§6§l?" : (voters.get(player.getUniqueId()) ? "§a§l✔" : "§c§l✗")));
            lore.add(" ");

            if(!hasVoted){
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
            if(voters.containsKey(player.getUniqueId())){
                Button.playFail(player);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new PollVoteMenu(poll));
        }
    }

    @RequiredArgsConstructor
    private static class PollInfoButton extends Button {

        private final Poll poll;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            Map<UUID, Boolean> voters = poll.getVoters();

            lore.add(" ");
            lore.add("§8┃ §7Informations :");
            lore.add(" §8» §7Autheur : §e" + GameAPI.getProfileHandler().getProfile(poll.getAuthor()).getName());
            lore.add(" §8» §7Date : §a" + TimeUtil.formatDate(poll.getCreatedAt()));
            lore.add(" §8» §7Durée : §b" + TimeUtil.niceTime(poll.getBaseTime()));
            lore.add(" §8» §7Status : " + (poll.isActive() ? "§a§l✔" : "§c§l✗"));
            lore.add(" §8» §7Stop : " + (poll.isForcedStop() ? "§a§l✔" : "§c§l✗"));
            lore.add(" ");
            lore.add("§8┃ §7Sondage :");
            lore.add(" §8» §7Question : §e" + poll.getQuestion());
            lore.add(" §8» §7Vote : §b" + (!voters.containsKey(player.getUniqueId()) ? "§6§l?" : (voters.get(player.getUniqueId()) ? "§a§l✔" : "§c§l✗")) + " §8(§a§l" + poll.getYes() + "§8) (§c§l" + poll.getNo() + "§8)");
            lore.add(" ");
            lore.add("§4§l» §c§mCliquez-ici pour y accéder");

            return new ItemBuilder(Heads.RED_DYE.toItemStack())
                    .setName("§6" + poll.getId())
                    .setLore(lore)
                    .hideItemFlags()
                    .toItemStack();
        }
    }
}
