package fr.akiramc.uhc.game.configuration.menu.inventory;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.list.ConfigurationInventories;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class StartInventoryMenu extends Menu {
    private final GameEngine gameEngine;

    private final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return "Inventaire de départ";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        int i = 0;

        ConfigurationInventories inventories = gameEngine.getGameHandler().getGameConfiguration().getInventories();
        for (ItemStack item : inventories.getStartInventory()) {
            if (item == null || item.getType() == Material.AIR) {
                i++;
                continue;
            }
            buttons.put(i++, new DisplayButton(item));
        }

        for (int j = 36; j < 45; j++) {
            buttons.put(j, new DisplayButton(new ItemStack(Material.STAINED_GLASS_PANE, 1, (byte) 15)));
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

        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (profile.hasHostAccess()) {
            buttons.put(44, new ChangeInventoryButton());
        }

        return buttons;
    }

    public class ChangeInventoryButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BANNER).setDurability(10).setName("§6§lModifier l'inventaire").setLore(
                    "§7Permet de modifier l'inventaire",
                    "§7de départ des joueurs.",
                    "",
                    "§6§l» §eCliquez-ici pour modifier"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (gameEngine.getGameHandler().getGameState() != GameState.WAITING) {
                player.sendMessage(CC.prefix("§cTu peux pas utiliser cet item en jeu.", CC.UHC_PREFIX));
                return;
            }

            ConfigurationInventories inventories = gameEngine.getGameHandler().getGameConfiguration().getInventories();
            if (inventories.getInventoryEditor() != null) {
                player.sendMessage(CC.prefix("§cUn joueur est déjà en train de modifier l'inventaire de départ.", CC.UHC_PREFIX));
                return;
            }

            player.getInventory().clear();
            player.getInventory().setArmorContents(null);
            player.setGameMode(GameMode.CREATIVE);
            player.closeInventory();
            player.getInventory().setContents(inventories.getStartInventory());
            player.getInventory().setArmorContents(inventories.getStartArmor());

            player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
            player.sendMessage(" ");
            player.sendMessage(" §8» §e§lAide - Configuration d'inventaire:");
            player.sendMessage(" ");
            player.sendMessage("  §e§lExplication:");
            player.sendMessage("  §7■ §fÉquipez les objets que vous souhaitez sur");
            player.sendMessage("     §fles zones libres de votre inventaire.");
            player.sendMessage("  §e§lCommandes:");
            player.sendMessage("  §7■ §6/§efinish §f§l» §7Sauvegarde l'inventaire");
            player.sendMessage("  §7■ §6/§eh enchant §f§l» §7Enchanter un item");
            player.sendMessage(" ");
            player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");

            inventories.setInventoryEditor(player.getUniqueId());
        }
    }

}
