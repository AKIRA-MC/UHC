package fr.akiramc.uhc.profile.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.player.menu.staff.ViewInventoryMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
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
public class SpectatorViewPlayersCommand extends PaginatedMenu {
    private final GameEngine gameEngine;

    private boolean onlyAlivePlayers;
    private Camp onlyCamp = null;

    public SpectatorViewPlayersCommand(GameEngine gameEngine, boolean onlyAlivePlayers) {
        this.gameEngine = gameEngine;
        this.onlyAlivePlayers = onlyAlivePlayers;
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
                lore.add(" §8» " + (onlyCamp == null ? "§c" : "§7") + "Tous les joueurs");
                for (Camp camp : gameEngine.getModuleHandler().getCurrentModule().getCamps()) {
                    if (camp.equals(onlyCamp)) {
                        lore.add(" §8» " + camp.getColor() + camp.getName());
                    } else {
                        lore.add(" §8» §7" + camp.getName());
                    }
                }
                lore.add(" ");
                lore.add("§f§l» §eCliquez-ici pour changer");

                return new ItemBuilder(Heads.INFO.createItemStack(player)).setName("§a§lCamp").setLore(lore).toItemStack();
            }

            @Override
            public void clicked(Player player, ClickType clickType) {
                List<Camp> possibleCamps = new ArrayList<>(gameEngine.getModuleHandler().getCurrentModule().getCamps());

                if (onlyCamp == null) {
                    player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1f, 1f);
                    onlyCamp = possibleCamps.get(0);
                    return;
                }

                int index = possibleCamps.indexOf(onlyCamp) + 1;
                if (index >= possibleCamps.size()) {
                    player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1f, 1f);
                    onlyCamp = null;
                    return;
                }

                player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1f, 1f);
                onlyCamp = possibleCamps.get(index);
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
                        " §8» §7Uniquement les joueurs en vie",
                        " §8» §7Tous les joueurs depuis le début",
                        " ",
                        "§f§l» §eCliquez-ici pour changer"
                ));
                if (onlyAlivePlayers) {
                    lore.set(3, " §8» §aUniquement les joueurs en vie");
                } else {
                    lore.set(4, " §8» §aTous les joueurs depuis le début");
                }

                return new ItemBuilder(Heads.VALIDATE.createItemStack(player)).setName("§a§lFiltrage").setLore(lore).toItemStack();
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
                EngineGameProfile profile = gameEngine.getProfileHandler().getProfile(player);
                profile.setHideDeadPlayers(!onlyAlivePlayers);

                player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1f, 1f);
                onlyAlivePlayers = !onlyAlivePlayers;
                BukkitAPI.getMenuHandler().openMenu(player, SpectatorViewPlayersCommand.this);
            }
        });

        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<GameProfile> validProfiles = new ArrayList<>();
        for (GameProfile profile : gameEngine.getProfileHandler().getProfiles()) {
            if (onlyCamp != null && profile.getCamp() == null) {
                continue;
            }

            if (onlyCamp != null && profile.getCamp() != onlyCamp) {
                continue;
            }

            if ((onlyAlivePlayers && !profile.isAlive()) || (!profile.isAlive() && profile.getRole() == null)) {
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
                    (profile.getCamp() == null ? "§a" : profile.getCamp().getColor()) + profile.getRole().getName());
            boolean fullAccess = gameEngine.getGameHandler().isPrivateServer() || gameEngine.getProfileHandler().getProfile(player).hasHostAccess();

            lore.add(" ");
            lore.add("§8┃ Statistiques:");
            lore.add(" §8» §7Kills: §4" + profile.getKills());
            lore.add(" §8» §7Assists: §c" + profile.getAssists());
            lore.add(" §8» §7Or miné: §e" + profile.getMinedGold());
            lore.add(" §8» §7Diamants miné: §b" + profile.getMinedDiamonds());
            lore.add(" ");
            if (fullAccess) {
                lore.add("§8┃ Rôle:");
                lore.add(" §8» §7Rôle: " + roleFormat);
                lore.add(" §8» §7Camp: " + (profile.getCamp() == null ? "§cAucun" : profile.getCamp().getColor() + profile.getCamp().getName()));
                gameEngine.getModuleHandler().getCurrentModule().getAdditionalInformation(profile).forEach((key, value) -> {
                    lore.add(" §8» §7" + key + ": §e" + value);
                });
                lore.add(" ");
            }
            if (profile.isAlive()) {
                if (profile.getPlayer() == null) {
                    lore.add("§4§l» §cCe joueur est hors-ligne");
                } else {
                    lore.add("§f§l» §eClic-gauche:§f Se téléporter");
                    lore.add("§f§l» §eClic-droit:§f Ouvrir l'inventaire");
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

            if (clickType.isRightClick()) {
                BukkitAPI.getMenuHandler().openMenu(player, new ViewInventoryMenu(playerProfile));
            } else if (clickType.isLeftClick()) {
                player.closeInventory();
                player.teleport(playerProfile);
            }
        }
    }
}
