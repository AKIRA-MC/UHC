package fr.rhodless.uhc.menu.player;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@RequiredArgsConstructor
public class SpectatorViewPlayersCommand extends PaginatedMenu {
    private final boolean onlyAlivePlayers;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Joueurs";
    }

    @Override
    public int getGlassColor() {
        return 5;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                List<String> lore = new ArrayList<>(Arrays.asList(
                        "§fPermet de §achanger §fle filtrage du",
                        "§fmenu §espectateur§f.",
                        " ",
                        "§8▎ §fUniquement les joueurs en vie",
                        "§8▎ §fTous les joueurs depuis le début",
                        " ",
                        "§6§l» §eCliquez-ici pour changer"
                ));
                if (onlyAlivePlayers) {
                    lore.set(3, "§8▎ §aUniquement les joueurs en vie");
                } else {
                    lore.set(4, "§8▎ §aTous les joueurs depuis le début");
                }

                return new ItemBuilder(Heads.VALIDATE.toItemStack()).setName("§a§lFiltrage").setLore(lore).toItemStack();
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
                GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
                profile.setOnlyShowAlivePlayersSpectatorMenu(!onlyAlivePlayers);

                BukkitAPI.getMenuHandler().openMenu(player, new SpectatorViewPlayersCommand(!onlyAlivePlayers));
            }
        });

        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<GameProfile> validProfiles = new ArrayList<>();
        for (GameProfile profile : GameAPI.getProfileHandler().getProfiles()) {
            if ((onlyAlivePlayers && !profile.isAlive()) || (!profile.isAlive() && profile.getRole() == null)) {
                continue;
            }

            validProfiles.add(profile);
        }
        validProfiles.sort(Comparator.comparing(GameProfile::isAlive));

        if (validProfiles.isEmpty()) {
            buttons.put(7, new Button() {
                @Override
                public ItemStack getItem(Player player) {
                    return new ItemBuilder(Material.BARRIER).setName("§c§lAucun Joueur").setLore(
                            "§cIl semblerait qu'il n'y ai aucun",
                            "§cjoueur à afficher"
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
    private static class PlayerSpectatorButton extends Button {
        private final GameProfile profile;

        @Override
        public ItemStack getItem(Player player) {
            boolean alive = profile.isAlive();

            List<String> lore = new ArrayList<>();
            if (alive) {
                lore.add("§fPermet de vous §atéléporter §fsur le");
                lore.add("§fjoueur §e" + profile.getName() + "§f.");
                lore.add(" ");
            }

            String roleFormat = (profile.getRole() == null ? "§cAucun" :
                    (profile.getCamp() == null ? "§a" : profile.getCamp().getColor()) + profile.getRole().getName());
            lore.add("§8▎ §fRôle : " + roleFormat);
            lore.add("§8▎ §fCamp : " + (profile.getCamp() == null ? "§cAucun" : profile.getCamp().getColor() + profile.getCamp().getName()));
            GameAPI.getModuleHandler().getCurrentModule().getAdditionalSpectatorInformation(profile).forEach((key, value) -> {
                lore.add("§8▎ §f" + key + " : §e" + value);
            });
            lore.add(" ");
            if (profile.isAlive()) {
                if (profile.getPlayer() == null) {
                    lore.add("§6§l» §cCe joueur est hors-ligne");
                } else {
                    lore.add("§6§l» §eCliquez-ici pour vous téléporter");
                }
            } else {
                lore.add("§6§l» §cCe joueur est mort");
            }

            return new ItemBuilder(Material.SKULL_ITEM).setName("§e§l" + profile.getName()).setDurability((byte) SkullType.PLAYER.ordinal())
                    .setSkullOwner(profile.getName()).setAmount(profile.isAlive() ? 1 : 0).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (!profile.isAlive() || profile.getPlayer() == null) {
                return;
            }

            player.closeInventory();
            player.teleport(profile.getPlayer());
        }
    }
}
