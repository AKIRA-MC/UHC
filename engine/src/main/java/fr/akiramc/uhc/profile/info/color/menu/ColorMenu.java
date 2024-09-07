package fr.akiramc.uhc.profile.info.color.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.color.WrappedColor;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class ColorMenu extends PaginatedMenu {
    private final GameEngine gameEngine;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Couleurs";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<EngineGameProfile> profiles = gameEngine.getGameHandler().getPlayers().stream()
                .map(gameEngine.getProfileHandler()::getProfile)
                .sorted(Comparator.comparing(GameProfile::getName))
                .toList();

        for (EngineGameProfile profile : profiles) {
            buttons.put(buttons.size(), new ColorButton(profile));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (gameEngine.getGameHandler().getPlayers().isEmpty()) {
            buttons.put(22, new EmptyButton());
        }

        return buttons;
    }

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucun Joueur").setLore(
                    "§7Il n'y a aucun joueur",
                    "§7pour le moment."
            ).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class ColorButton extends Button {
        private final GameProfile profile;

        @Override
        public ItemStack getItem(Player player) {
            GameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
            WrappedColor color = playerProfile.getColor().getColor(profile);
            List<String> lore = new ArrayList<>();
            lore.add("§7Permet d'attribuer une couleure");
            lore.add("§7à ce joueur.");
            lore.add(" ");
            lore.add("§f§l» §eClic-droit: §fChanger");
            lore.add("§f§l» §eTouche-drop: §cRéinitialiser");

            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(profile.getName()).setLore(lore)
                    .setName((color == null ? ChatColor.WHITE : color.getChatColor()) + "§l" + profile.getName()).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (clickType == ClickType.DROP) {
                GameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
                playerProfile.getColor().setColor(profile, null);
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ColorChangeMenu(gameEngine, Collections.singletonList(profile), ColorMenu.this));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return clickType == ClickType.DROP;
        }
    }
}
