package fr.akiramc.uhc.game.team.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.game.team.Team;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.banner.Pattern;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class TeamSelectorMenu extends PaginatedMenu {
    private final GameEngine gameEngine;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Sélection d'équipe";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new RandomTeamButton());

        for (Team team : gameEngine.getGameHandler().getTeamHandler().getTeams()) {
            buttons.put(buttons.size(), new TeamButton(team));
        }

        return buttons;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    private class RandomTeamButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
            boolean hasTeam = gameProfile.getTeam() != null;

            return new ItemBuilder(Heads.DICE.createItemStack(player)).setName("§f§lÉquipe aléatoire " + (!hasTeam ? "§a§l✔" : "")).setLore(
                    "§7Permet de ne rejoindre",
                    "§caucune§7 équipe.",
                    " ",
                    (hasTeam ? "§6§l» §e" : "§4§l» §c§m") + "Clique pour rejoindre"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (gameEngine.getGameHandler().getGameState() != GameState.WAITING) {
                return;
            }

            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
            Team team = gameProfile.getTeam();
            if (team == null) {
                return;
            }

            gameProfile.setTeam(null);
            gameProfile.setOriginalTeam(null);
            gameProfile.refreshHotbar();
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    @RequiredArgsConstructor
    private class TeamButton extends Button {
        private final Team team;

        @Override
        public ItemStack getItem(Player player) {
            int maxSize = gameEngine.getGameHandler().getGameConfiguration().getTeams().getTeamSize();
            String size = "§8(" + team.getBaseColor() + "§l" + team.getMembers().size() + team.getBaseColor() + "/" + maxSize + "§8)";
            List<String> lore = new ArrayList<>();
            lore.add("§7Permet de rejoindre cette");
            lore.add("§7équipe.");
            lore.add(" ");
            for (int i = 0; i < maxSize; i++) {
                UUID teamMember = team.getMembers().size() > i ? team.getMembers().get(i).getUniqueId() : null;
                if (teamMember == null) {
                    lore.add(" §8▪ §7§oPlace disponible");
                } else {
                    GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(teamMember);
                    lore.add(" §8▪ " + team.getPrefix() + gameProfile.getName());
                }
            }

            boolean full = team.getMembers().size() >= maxSize;
            lore.add(" ");
            if (full) {
                lore.add("§4§l» §cÉquipe pleine");
            } else {
                lore.add("§6§l» §eClique pour rejoindre");
            }

            ItemBuilder builder = new ItemBuilder(Material.BANNER).setBannerColor(team.getDyeColor())
                    .setName(team.getBaseColor() + "Équipe " + team.getPrefix() + team.getName() + " " + size)
                    .setLore(lore);
            for (Pattern pattern : gameEngine.getGameHandler().getTeamHandler().getPatterns(team)) {
                builder.addBannerPattern(pattern);
            }
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (gameEngine.getGameHandler().getGameState() != GameState.WAITING) {
                return;
            }

            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
            if (team.getMembers().size() >= gameEngine.getGameHandler().getGameConfiguration().getTeams().getTeamSize()) {
                player.sendMessage(CC.prefix("§cCette équipe est pleine.", CC.UHC_PREFIX));
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
                return;
            }

            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
            gameProfile.setTeam(team);
            gameProfile.setOriginalTeam(team);
            gameProfile.refreshHotbar();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
