package fr.akiramc.uhc.module.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.menu.roles.EditRolesCamp;
import fr.akiramc.uhc.module.menu.timer.ModuleTimersMenu;
import fr.akiramc.uhc.module.menu.timer.RolesTimerMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class ModuleMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    public static ItemBuilder getRolesTimerItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.COMPASS).setName("§e§lAnnonce des Rôles").setLore(
                "§fPermet de §aconfigurer §fle timer de",
                "§fl'annonce des §erôles§f.",
                "",
                " §8» §fRôles : §a" + TimeUtil.niceTime(gameEngine.getGameHandler().getGameConfiguration().getTimers().getRolesTimer()),
                "",
                CC.CLICK_ME
        );
    }

    @Override
    public int getGlassColor() {
        return 10;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(3, new EventsButton());
        buttons.put(4, new TimersButton());
        buttons.put(5, new DisplayButton(new ItemBuilder(Heads.SOON.toItemStack()).setName("§8§lProchainement").setLore(
                "§fCette fonctionnalité n'est toujours pas",
                "§fdisponible, mais elle le sera bientôt."
        ).toItemStack()));

        buttons.put(18, new RolesTimerButton());
        buttons.put(26, new HiddenCompositionButton());

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        buttons.put(21, new ViewCampButton(gameEngine, ModuleMenu.this, module.getHeroesCamp()));
        buttons.put(22, new ViewOtherCampsButton());
        buttons.put(23, new ViewCampButton(gameEngine, ModuleMenu.this, module.getVillainsCamp()));
        if (module.getOtherCamp() != null) {
            buttons.put(31, new ViewCampButton(gameEngine, ModuleMenu.this, module.getOtherCamp()));
        }

        if (oldMenu != null) {
            buttons.put(40, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return "Module " + gameEngine.getModuleHandler().getCurrentModule().getName();
    }

    private class HiddenCompositionButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.EYE_OF_ENDER).setName("§e§lComposition cachée").setLore(
                    "§fPermet de §adéfinir §fsi la composition",
                    "§fsera visible par tous.",
                    "",
                    " §8» §fComposition: " + (gameEngine.getGameHandler().getGameConfiguration().isHiddenComposition() ? "§cCachée" : "§aVisible"),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();
            gameConfiguration.setHiddenComposition(!gameConfiguration.isHiddenComposition());
        }
    }

    @RequiredArgsConstructor
    public static class ViewCampButton extends Button {
        private final GameEngine gameEngine;

        private final Menu oldMenu;
        private final Camp camp;

        @Override
        public ItemStack getItem(Player p0) {
            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.add("§8┃ §7Camps :");
            for (Camp camp : gameEngine.getModuleHandler().getCurrentModule().getCamps()) {
                int enabledRoles = (int) gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles(camp).stream()
                        .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                        .count();
                int totalRoles = (int) gameEngine.getModuleHandler().getCurrentModule().getRoles().stream()
                        .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                        .count();
                lore.add(" §8» " + camp.getColor() + camp.getName() + " §8: §7" + enabledRoles + "§8/§7" + totalRoles);
            }
            lore.add(" ");
            lore.add("§8┃ §7Informations :");
            int enabledRoles = gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles().size();
            int allRoles = gameEngine.getModuleHandler().getCurrentModule().getRoles().size();
            lore.add(" §8» §7Rôles activés : §f" + enabledRoles + "§8/§f" + allRoles);
            lore.add(" §8» §7Joueurs : §f" + gameEngine.getGameHandler().getPlayers().size() + "§8/§f" +
                    gameEngine.getGameHandler().getGameConfiguration().getSlots());
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            return new ItemBuilder(camp.getDisplay()).setName(camp.getColor() + camp.getName()).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new EditRolesCamp(gameEngine, camp, oldMenu));
        }
    }

    private class TimersButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.WATCH).setName("§e§lTimers").setLore(
                    "§fPermet de §aconfigurer §ftous les timers",
                    "§fdu §emodule§f.",
                    "",
                    " §8» §fNombre de timers : §a" + gameEngine.getModuleHandler().getTimers().size(),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ModuleTimersMenu(gameEngine, ModuleMenu.this));
        }
    }

    private class EventsButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BOOK).setName("§e§lEvents").setLore(
                    "§fPermet de §aconfigurer §ftous les events",
                    "§fdu §emodule§f.",
                    "",
                    " §8» §fNombre d'events : §a" + gameEngine.getModuleHandler().getEvents().size(),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ModuleEventsMenu(gameEngine, ModuleMenu.this));
        }
    }

    private class RolesTimerButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getRolesTimerItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new RolesTimerMenu(gameEngine, ModuleMenu.this));
        }
    }

    private class ViewOtherCampsButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.add("§8┃ §7Camps :");
            for (Camp camp : gameEngine.getModuleHandler().getCurrentModule().getCamps()) {
                int enabledRoles = (int) gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles(camp).stream()
                        .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                        .count();
                int totalRoles = (int) gameEngine.getModuleHandler().getCurrentModule().getRoles().stream()
                        .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                        .count();
                lore.add(" §8» " + camp.getColor() + camp.getName() + " §8: §7" + enabledRoles + "§8/§7" + totalRoles);
            }
            lore.add(" ");
            lore.add("§8┃ §7Informations :");
            int enabledRoles = gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles().size();
            int allRoles = gameEngine.getModuleHandler().getCurrentModule().getRoles().size();
            lore.add(" §8» §7Rôles activés : §f" + enabledRoles + "§8/§f" + allRoles);
            lore.add(" §8» §7Joueurs : §f" + gameEngine.getGameHandler().getPlayers().size() + "§8/§f" +
                    gameEngine.getGameHandler().getGameConfiguration().getSlots());
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            return new ItemBuilder(Material.NETHER_STAR).setName("§eAutres Camps").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            List<Camp> otherCamps = new ArrayList<>();
            Module module = gameEngine.getModuleHandler().getCurrentModule();
            for (Camp camp : module.getCamps()) {
                if (camp.equals(module.getVillainsCamp()) || camp.equals(module.getHeroesCamp()) || camp.equals(module.getOtherCamp())) {
                    continue;
                }

                otherCamps.add(camp);
            }
            BukkitAPI.getMenuHandler().openMenu(player, new EditRolesCamp(gameEngine, otherCamps, ModuleMenu.this));
        }
    }
}
