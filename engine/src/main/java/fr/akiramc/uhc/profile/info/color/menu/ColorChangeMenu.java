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
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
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
    public int getGlassColor() {
        return 5;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int i = 10;
        for (Camp camp : gameEngine.getModuleHandler().getCurrentModule().getCamps()) {
            buttons.put(i, new ColorButton(camp));
            i++;
        }

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class ColorButton extends Button {
        private final Camp camp;

        @Override
        public ItemStack getItem(Player player) {
            GameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
            boolean alreadySelected = playerProfile.getColor().getColor(profile) == camp;

            return new ItemBuilder(camp.getDisplay()).setName(camp.getColor() + camp.getName()).setLore(
                    alreadySelected ? "§4§l» §c§mDéjà sélectionné" : "§6§l» §eCliquez-ici pour attribuer"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (oldMenu == null) {
                player.closeInventory();
            } else {
                BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
            }

            GameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
            playerProfile.getColor().setColor(profile, camp);
        }
    }
}
