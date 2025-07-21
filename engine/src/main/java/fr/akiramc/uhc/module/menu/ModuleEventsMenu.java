package fr.akiramc.uhc.module.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.event.ModuleEvent;
import fr.akiramc.uhc.module.menu.timer.ModuleEventPercentageMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class ModuleEventsMenu extends PaginatedMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Events";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (ModuleEvent event : gameEngine.getModuleHandler().getEvents()) {
            buttons.put(buttons.size(), new ModuleEventButton(event));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class ModuleEventButton extends Button {
        private final ModuleEvent event;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(event.getDescription());
            lore.addAll(List.of(
                    "",
                    " §a▪ §fStatus: §a" + (event.isActive() ? "§aActivé" : "§cDésactivé"),
                    " §e▪ §fPourcentage: §e" + event.getPercentage() + "%",
                    "",
                    "§6§l» §eClic-gauche: §fToggle l'évènement",
                    "§6§l» §eClic-droit: §fConfigurer les pourcentages"
            ));

            return new ItemBuilder(event.getDisplay()).setName("§e§l" + event.getName()).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (clickType == ClickType.RIGHT || clickType == ClickType.SHIFT_RIGHT) {
                BukkitAPI.getMenuHandler().openMenu(player, new ModuleEventPercentageMenu(gameEngine, ModuleEventButton.this, ModuleEventsMenu.this, event));
            } else if (clickType == ClickType.LEFT || clickType == ClickType.SHIFT_LEFT) {
                event.setActive(!event.isActive());
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
