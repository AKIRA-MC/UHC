package fr.rhodless.uhc.menu.host.inventory;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.button.DisplayButton;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.config.list.ConfigurationInventories;
import fr.rhodless.uhc.game.state.GameState;
import fr.rhodless.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@RequiredArgsConstructor
public class StartInventoryMenu extends Menu {
    private final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return "Inventaire de départ";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int i = 0;

        ConfigurationInventories inventories = GameAPI.getGameHandler().getGameConfiguration().getInventories();
        for (ItemStack item : inventories.getStartInventory()) {
            if (item == null || item.getType() == Material.AIR) {
                i++;
                continue;
            }
            buttons.put(i++, new DisplayButton(item));
        }

        for (int j = 36; j < 45; j++) {
            buttons.put(j, new DisplayButton(new ItemStack(Material.STAINED_GLASS_PANE, 1, (byte) 10)));
        }

        int k = 36;
        for (ItemStack armor : inventories.getStartArmor()) {
            if (armor == null || armor.getType() == Material.AIR) {
                k++;
                continue;
            }
            buttons.put(k++, new DisplayButton(armor));
        }

        if (oldMenu != null) {
            buttons.put(40, new BackButton(oldMenu));
        }

        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        if (profile.hasHostAccess()) {
            buttons.put(44, new ChangeInventoryButton());
        }

        return buttons;
    }

    public static class ChangeInventoryButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BANNER).setDurability(10).setName("§e§lModifier l'inventaire").setLore(
                    "§fPermet de modifier l'inventaire de départ",
                    "§fdonné en début de game",
                    "",
                    "§6§l» §eCliquez-ici pour modifier"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (GameAPI.getGameHandler().getGameState() != GameState.WAITING) {
                player.sendMessage(CC.error("Vous ne pouvez pas utiliser cet item pendant la partie"));
                return;
            }

            ConfigurationInventories inventories = GameAPI.getGameHandler().getGameConfiguration().getInventories();
            if (inventories.getInventoryEditor() != null) {
                player.sendMessage(CC.error("Un joueur est déjà en train de modifier l'inventaire de départ."));
                return;
            }

            player.getInventory().clear();
            player.getInventory().setArmorContents(null);
            player.setGameMode(GameMode.CREATIVE);
            player.closeInventory();
            player.getInventory().setContents(inventories.getStartInventory());
            player.getInventory().setArmorContents(inventories.getStartArmor());

            player.sendMessage(" ");
            player.sendMessage(CC.prefix("§fVous êtes en mode §aédition§f de l'§einventaire§f de départ."));
            player.sendMessage(CC.prefix("§fAjoutez des §fitems§f dans votre inventaire pour les ajouter à l'inventaire de §adépart§f."));
            TextComponent textComponent = new TextComponent(CC.prefix("§fPour §equitter§f le mode édition, §acliquez-ici §fou utilisez la commande §a/finish§f."));
            textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/finish"));
            player.spigot().sendMessage(textComponent);
            player.sendMessage(" ");

            inventories.setInventoryEditor(player.getUniqueId());
        }
    }

}
