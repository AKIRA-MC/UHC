package fr.akiramc.uhc.profile.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.team.Team;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class SpectatorViewMenu extends PaginatedMenu {
    private final GameEngine gameEngine;

    private boolean onlyAlivePlayers;
    private Team onlyTeam = null;

    private final List<Team> teams = new ArrayList<>();

    public SpectatorViewMenu(GameEngine gameEngine, boolean onlyAlivePlayers) {
        this.gameEngine = gameEngine;
        this.onlyAlivePlayers = onlyAlivePlayers;

        for (GameProfile profile : gameEngine.getProfileHandler().getProfiles()) {
            if (profile.getTeam() != null && !teams.contains(profile.getTeam())) {
                teams.add(profile.getTeam());
            }
        }
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Spectateur";
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(18, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                List<String> lore = new ArrayList<>(Arrays.asList(
                        "§7Permet de changer le filtrage du",
                        "§7menu spectateur.",
                        " "
                ));
                lore.add(" §8▪ " + (onlyTeam == null ? "§c" : "§7") + "Tous les joueurs");
                for (Team team : teams) {
                    if (team.equals(onlyTeam)) {
                        lore.add(" §8▪ " + team.getPrefix() + team.getName());
                    } else {
                        lore.add(" §8▪ §7" + team.getName());
                    }
                }
                lore.add(" ");
                lore.add("§6§l» §eCliquez-ici pour changer");

                return new ItemBuilder(Heads.INFO.createItemStack(player)).setName("§a§lÉquipe").setLore(lore).toItemStack();
            }

            @Override
            public void clicked(Player player, ClickType clickType) {
                if (onlyTeam == null) {
                    player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1f, 1f);
                    onlyTeam = teams.getFirst();
                    return;
                }

                int index = teams.indexOf(onlyTeam) + 1;
                if (index >= teams.size()) {
                    player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1f, 1f);
                    onlyTeam = null;
                    return;
                }

                player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1f, 1f);
                onlyTeam = teams.get(index);
            }

            @Override
            public boolean shouldUpdate(Player player, ClickType clickType) {
                return true;
            }
        });

        buttons.put(4, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                List<String> lore = new ArrayList<>(Arrays.asList(
                        "§7Permet de §achanger §7le filtrage",
                        "§7du menu §espectateur§7.",
                        " ",
                        " §8▪ §7Uniquement les joueurs en vie",
                        " §8▪ §7Tous les joueurs depuis le début",
                        " ",
                        "§6§l» §eCliquez-ici pour changer"
                ));
                if (onlyAlivePlayers) {
                    lore.set(3, " §8▪ §aUniquement les joueurs en vie");
                } else {
                    lore.set(4, " §8▪ §aTous les joueurs depuis le début");
                }

                return new ItemBuilder(Heads.VALIDATE.createItemStack(player)).setName("§a§lFiltrage").setLore(lore).toItemStack();
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
                EngineGameProfile profile = gameEngine.getProfileHandler().getProfile(player);
                profile.setHideDeadPlayers(!onlyAlivePlayers);

                player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1f, 1f);
                onlyAlivePlayers = !onlyAlivePlayers;
                BukkitAPI.getMenuHandler().openMenu(player, SpectatorViewMenu.this);
            }
        });

        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<GameProfile> validProfiles = new ArrayList<>();
        for (GameProfile profile : gameEngine.getProfileHandler().getProfiles()) {
            if (onlyTeam != null && profile.getTeam() == null) {
                continue;
            }

            if (onlyTeam != null && profile.getTeam() != onlyTeam) {
                continue;
            }

            if ((onlyAlivePlayers && !profile.isAlive())) {
                continue;
            }

            validProfiles.add(profile);
        }
        validProfiles.sort(Comparator.comparing(GameProfile::isAlive));

        if (validProfiles.isEmpty()) {
            buttons.put(10, new Button() {
                @Override
                public ItemStack getItem(Player player) {
                    return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lAucun Joueur").setLore(
                            "§7Il n'y a aucun joueur",
                            "§7à afficher"
                    ).toItemStack();
                }
            });

            return buttons;
        }

        for (GameProfile validProfile : validProfiles) {
            buttons.put(buttons.size(), new PlayerSpectatorButton(validProfile));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class PlayerSpectatorButton extends Button {
        private final GameProfile profile;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();

            String roleFormat = (profile.getRole() == null ? "§cAucun" :
                    (profile.getTeam() == null ? "§a" : profile.getTeam().getBaseColor()) + profile.getRole().getName());
            boolean fullAccess = gameEngine.getGameHandler().isPrivateServer() || gameEngine.getProfileHandler().getProfile(player).hasHostAccess();

            lore.add(" ");
            lore.add("§6┃ §f§lStatistiques:");
            lore.add(" §4▪ §fKills: §4" + profile.getKills());
            lore.add(" §c▪ §fAssists: §c" + profile.getAssists());
            lore.add(" §e▪ §fOr miné: §e" + profile.getMinedGold());
            lore.add(" §b▪ §fDiamants miné: §b" + profile.getMinedDiamonds());
            lore.add(" ");
            if (fullAccess) {

                Team team = profile.getTeam() == null ? null : profile.getTeam();

                lore.add("§6┃ §f§lRôle:");
                lore.add(" §6▪ §fRôle: " + roleFormat);
                lore.add(" §6▪ §fÉquipe: " + (team == null ? "§cAucun" : team.getPrefix() + team.getName()));
                gameEngine.getModuleHandler().getCurrentModule().getAdditionalInformation(profile).forEach((key, value) -> {
                    lore.add(" §e▪ §f" + key + ": §e" + value);
                });
                lore.add(" ");
            }
            if (profile.isAlive()) {
                if (profile.getPlayer() == null) {
                    lore.add("§4§l» §cCe joueur est hors-ligne");
                } else {
                    lore.add("§6§l» §eCliquez-ici pour vous téléporter");
                }
            } else {
                lore.add("§4§l» §cCe joueur est mort");
            }

            return new ItemBuilder(Material.SKULL_ITEM).setName("§6§l" + profile.getName()).setDurability((byte) SkullType.PLAYER.ordinal())
                    .setSkullOwner(profile.getName()).setAmount(profile.isAlive() ? 1 : 0).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (!profile.isAlive() || profile.getPlayer() == null) {
                return;
            }

            Player playerProfile = profile.getPlayer();
            player.closeInventory();
            player.teleport(playerProfile);
        }
    }
}
