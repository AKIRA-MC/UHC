package fr.akiramc.uhc.menu.host.module;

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
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.game.config.GameConfiguration;
import fr.akiramc.uhc.menu.host.module.roles.EditRolesCamp;
import fr.akiramc.uhc.menu.host.module.timer.ModuleTimersMenu;
import fr.akiramc.uhc.menu.host.module.timer.RolesTimerMenu;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.camp.Camp;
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
    private final Menu oldMenu;

    public static ItemBuilder getRolesTimerItem() {
        return new ItemBuilder(Material.COMPASS).setName("§e§lAnnonce des Rôles").setLore(
                "§fPermet de §aconfigurer §fle timer de",
                "§fl'annonce des §erôles§f.",
                "",
                " §8» §fRôles : §a" + TimeUtil.niceTime(GameAPI.getGameHandler().getGameConfiguration().getTimers().getRolesTimer()),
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

        buttons.put(21, new ViewCampButton(new ModuleMenu(oldMenu), GameAPI.getModuleHandler().getCurrentModule().getHeroesCamp()));
        buttons.put(22, new ViewOtherCampsButton());
        buttons.put(23, new ViewCampButton(new ModuleMenu(oldMenu), GameAPI.getModuleHandler().getCurrentModule().getVillainsCamp()));
        buttons.put(31, new ViewCampButton(new ModuleMenu(oldMenu), GameAPI.getModuleHandler().getCurrentModule().getOtherCamp()));

        if (oldMenu != null) {
            buttons.put(40, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return "Module " + GameAPI.getModuleHandler().getCurrentModule().getName();
    }

    private static class HiddenCompositionButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.EYE_OF_ENDER).setName("§e§lComposition cachée").setLore(
                    "§fPermet de §adéfinir §fsi la composition",
                    "§fsera visible par tous.",
                    "",
                    " §8» §fComposition: " + (GameAPI.getGameHandler().getGameConfiguration().isHiddenComposition() ? "§cCachée" : "§aVisible"),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = GameAPI.getGameHandler().getGameConfiguration();
            gameConfiguration.setHiddenComposition(!gameConfiguration.isHiddenComposition());
        }
    }

    @RequiredArgsConstructor
    public static class ViewCampButton extends Button {
        private final Menu oldMenu;
        private final Camp camp;

        @Override
        public ItemStack getItem(Player p0) {
            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.add("§8┃ §7Camps :");
            for (Camp camp : GameAPI.getModuleHandler().getCurrentModule().getCamps()) {
                int enabledRoles = (int) GameAPI.getGameHandler().getGameConfiguration().getEnabledRoles(camp).stream()
                        .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                        .count();
                int totalRoles = (int) GameAPI.getModuleHandler().getCurrentModule().getRoles().stream()
                        .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                        .count();
                lore.add(" §8» " + camp.getColor() + camp.getName() + " §8: §7" + enabledRoles + "§8/§7" + totalRoles);
            }
            lore.add(" ");
            lore.add("§8┃ §7Informations :");
            int enabledRoles = GameAPI.getGameHandler().getGameConfiguration().getEnabledRoles().size();
            int allRoles = GameAPI.getModuleHandler().getCurrentModule().getRoles().size();
            lore.add(" §8» §7Rôles activés : §f" + enabledRoles + "§8/§f" + allRoles);
            lore.add(" §8» §7Joueurs : §f" + GameAPI.getGameHandler().getPlayers().size() + "§8/§f" +
                    GameAPI.getGameHandler().getGameConfiguration().getSlots());
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            return new ItemBuilder(camp.getDisplay()).setName(camp.getColor() + camp.getName()).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new EditRolesCamp(camp, oldMenu));
        }
    }

    private class TimersButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.WATCH).setName("§e§lTimers").setLore(
                    "§fPermet de §aconfigurer §ftous les timers",
                    "§fdu §emodule§f.",
                    "",
                    " §8» §fNombre de timers : §a" + GameAPI.getModuleHandler().getTimers().size(),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ModuleTimersMenu(new ModuleMenu(oldMenu)));
        }
    }

    private class EventsButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BOOK).setName("§e§lEvents").setLore(
                    "§fPermet de §aconfigurer §ftous les events",
                    "§fdu §emodule§f.",
                    "",
                    " §8» §fNombre d'events : §a" + GameAPI.getModuleHandler().getEvents().size(),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ModuleEventsMenu(new ModuleMenu(oldMenu)));
        }
    }

    private class RolesTimerButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getRolesTimerItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new RolesTimerMenu(new ModuleMenu(oldMenu)));
        }
    }

    private class ViewOtherCampsButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.add("§8┃ §7Camps :");
            for (Camp camp : GameAPI.getModuleHandler().getCurrentModule().getCamps()) {
                int enabledRoles = (int) GameAPI.getGameHandler().getGameConfiguration().getEnabledRoles(camp).stream()
                        .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                        .count();
                int totalRoles = (int) GameAPI.getModuleHandler().getCurrentModule().getRoles().stream()
                        .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                        .count();
                lore.add(" §8» " + camp.getColor() + camp.getName() + " §8: §7" + enabledRoles + "§8/§7" + totalRoles);
            }
            lore.add(" ");
            lore.add("§8┃ §7Informations :");
            int enabledRoles = GameAPI.getGameHandler().getGameConfiguration().getEnabledRoles().size();
            int allRoles = GameAPI.getModuleHandler().getCurrentModule().getRoles().size();
            lore.add(" §8» §7Rôles activés : §f" + enabledRoles + "§8/§f" + allRoles);
            lore.add(" §8» §7Joueurs : §f" + GameAPI.getGameHandler().getPlayers().size() + "§8/§f" +
                    GameAPI.getGameHandler().getGameConfiguration().getSlots());
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            return new ItemBuilder(Material.NETHER_STAR).setName("§eAutres Camps").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            List<Camp> otherCamps = new ArrayList<>();
            Module module = GameAPI.getModuleHandler().getCurrentModule();
            for (Camp camp : module.getCamps()) {
                if (camp.equals(module.getVillainsCamp()) || camp.equals(module.getHeroesCamp()) || camp.equals(module.getOtherCamp())) {
                    continue;
                }

                otherCamps.add(camp);
            }
            BukkitAPI.getMenuHandler().openMenu(player, new EditRolesCamp(otherCamps, new ModuleMenu(oldMenu)));
        }
    }
}
