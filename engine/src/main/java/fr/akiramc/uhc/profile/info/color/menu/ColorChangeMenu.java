package fr.akiramc.uhc.profile.info.color.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class ColorChangeMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final GameProfile profile;
    private final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return "Couleur " + profile.getName();
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new ResetButton());

        int i = 11;
        for (Camp camp : gameEngine.getModuleHandler().getCurrentModule().getCamps()) {
            buttons.put(i, new ColorButton(camp));
            i++;
        }

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public int getSize() {
        return 9 * 3;
    }

    private class ResetButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.BARRIER);
            builder.setName("§c§lRéinitialiser");

            Camp camp = profile.getColor().getColor(profile);
            String color = camp == null ? "§cAucune" : camp.getColor() + camp.getName();

            List<String> lore = List.of(
                    "§7Permet de §eréinitialiser",
                    "§7la couleur attribuée à §b" + profile.getName() + "§7.",
                    " ",
                    " §8» §7Couleur: " + color,
                    " ",
                    "§f§l» §eCliquez-ici pour réinitialiser"
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            GameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
            playerProfile.getColor().setColor(profile, null);

            if (oldMenu == null) {
                player.closeInventory();
            } else {
                BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
            }
        }
    }

    @RequiredArgsConstructor
    private class ColorButton extends Button {
        private final Camp camp;

        @Override
        public ItemStack getItem(Player player) {
            GameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
            boolean alreadySelected = playerProfile.getColor().getColor(profile) == camp;

            return new ItemBuilder(camp.getDisplay()).setName(camp.getColor() + camp.getName()).setLore(
                    alreadySelected ? "§4§l» §c§mDéjà sélectionné" : "§f§l» §eCliquez-ici pour attribuer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            GameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
            playerProfile.getColor().setColor(profile, camp);

            if (oldMenu == null) {
                player.closeInventory();
            } else {
                BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
            }
        }
    }
}
