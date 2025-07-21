package fr.akiramc.uhc.module.menu.timer;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.timer.ModuleTimer;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class ModuleTimersMenu extends PaginatedMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    public static ItemBuilder getTimerItem(GameEngine gameEngine, ModuleTimer timer) {
        return new ItemBuilder(timer.getDisplay()).setName("§e§l" + timer.getName()).setLore(
                "§fCe timer fait partie du §amodule§f",
                "§f" + gameEngine.getModuleHandler().getCurrentModule().getName(),
                "",
                " §a▪ §fDurée: §a" + TimeUtil.niceTime(timer.getInitialDuration()),
                "",
                CC.CLICK_ME
        );
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Module Timers";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (ModuleTimer timer : gameEngine.getModuleHandler().getTimers()) {
            buttons.put(buttons.size(), new TimerButton(timer));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private class TimerButton extends Button {
        private final ModuleTimer timer;

        @Override
        public ItemStack getItem(Player player) {
            return getTimerItem(gameEngine, timer).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ChangeTimerMenu(gameEngine, timer, ModuleTimersMenu.this));
        }
    }
}
