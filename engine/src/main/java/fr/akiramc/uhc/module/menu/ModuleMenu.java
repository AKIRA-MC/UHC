package fr.akiramc.uhc.module.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.group.EngineGroupHandler;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.ModuleHandler;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.menu.roles.EditRolesCamp;
import fr.akiramc.uhc.module.menu.timer.RolesTimerMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class ModuleMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    public static ItemBuilder getRolesTimerItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.WATCH).setName("§6§lAnnonce des Rôles").setLore(
                "§7Permet de configurer le timer",
                "§7d'annonce des rôles.",
                "",
                " §8» §7Rôles: §a" + TimeUtil.niceTime(gameEngine.getGameHandler().getGameConfiguration().getTimers().getRolesTimer()),
                "",
                CC.CLICK_ME
        );
    }

    @Override
    public int getGlassColor() {
        return 11;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(10, new HiddenCompositionButton());
        buttons.put(22, new RolesTimerButton());

        buttons.put(18, new AutomaticGroupButton());

        Module module = gameEngine.getModuleHandler().getCurrentModule();

        List<Camp> allCamps = new ArrayList<>(module.getCamps());
        List<Camp> biggestCamps = new ArrayList<>(allCamps);
        biggestCamps.sort(Comparator.comparingInt(camp -> (int) module.getRoles().stream()
                .filter(info -> info.getCamp().equals(camp))
                .count()).reversed());
        biggestCamps.removeIf(camp -> camp.isSolo() || camp.isDisplayAsSolo());
        buttons.putAll(module.getCustomButtons());

        if (!biggestCamps.isEmpty()) {
            Camp camp = biggestCamps.get(0);
            buttons.put(21, new ViewCampButton(gameEngine, oldMenu, camp));
            allCamps.remove(camp);
        }
        if (biggestCamps.size() >= 2) {
            Camp camp = biggestCamps.get(1);
            buttons.put(23, new ViewCampButton(gameEngine, oldMenu, camp));
            allCamps.remove(camp);
        }
        if (biggestCamps.size() >= 3) {
            Camp camp = biggestCamps.get(2);
            buttons.put(3, new ViewCampButton(gameEngine, oldMenu, camp));
            allCamps.remove(camp);
        }
        buttons.put(5, new ViewOtherCampsButton(allCamps));

        if (oldMenu != null) {
            buttons.put(40, new BackButton(oldMenu));
        }

        return buttons;
    }

    private class AutomaticGroupButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            EngineGameHandler engineGameHandler = gameEngine.getGameHandler();
            EngineGroupHandler engineGroupHandler = engineGameHandler.getGroupHandler();

            List<String> lore = new ArrayList<>(Arrays.asList(
                    "§7Permet de changer l'état des",
                    "§7groupes automatiquement.",
                    "",
                    " §8» §7Groupes: " + (!engineGroupHandler.isAutomaticGroup() ? "§cManuels" : "§aAutomatiques"),
                    ""
            ));

            if (engineGroupHandler.getGroupParameters().isEmpty()) {
                lore.add("§4§l» §c§mCliquez-ici pour y accéder");
            } else {
                lore.add(CC.CLICK_ME);
            }

            return new ItemBuilder(Material.LEASH).setName("§6§lAutomatisation des Groupes").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            EngineGameHandler engineGameHandler = gameEngine.getGameHandler();
            EngineGroupHandler engineGroupHandler = engineGameHandler.getGroupHandler();

            if (engineGroupHandler.getGroupParameters().isEmpty()) {
                return;
            }

            engineGroupHandler.setAutomaticGroup(!engineGroupHandler.isAutomaticGroup());
        }
    }

    @Override
    public String getTitle(Player player) {
        return "Configuration du Module";
    }

    private class HiddenCompositionButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.NETHER_STAR).setName("§6§lComposition Cachée").setLore(
                    "§7Permet de cacher la composition",
                    "§7des rôles.",
                    "",
                    " §8» §7Composition: " + (gameEngine.getGameHandler().getGameConfiguration().isHiddenComposition() ? "§cCachée" : "§aVisible"),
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
    public class ViewCampButton extends Button {
        private final GameEngine gameEngine;

        private final Menu oldMenu;
        private final Camp camp;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.add("§8┃ Camps:");
            for (Camp camp : gameEngine.getModuleHandler().getCurrentModule().getCamps()) {
                int enabledRoles = (int) gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles(camp).stream()
                        .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                        .count();
                int totalRoles = (int) gameEngine.getModuleHandler().getCurrentModule().getRoles().stream()
                        .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                        .count();
                lore.add(" §8» " + camp.getColor() + camp.getName() + "§8: §7" + enabledRoles + "§8/§7" + totalRoles);
            }
            lore.add(" ");
            lore.add("§8┃ Informations:");
            int enabledRoles = gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles().size();
            int allRoles = gameEngine.getModuleHandler().getCurrentModule().getRoles().size();
            lore.add(" §8» §7Rôles activés: §a§l" + enabledRoles + "§a/§a§l" + allRoles);
            lore.add(" §8» §7Joueurs: §a§l" + gameEngine.getGameHandler().getPlayers().size() + "§a/§a§l" +
                    gameEngine.getGameHandler().getGameConfiguration().getSlots());
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            int campEnabledRoles = (int) gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles(camp).stream()
                    .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                    .count();
            return new ItemBuilder(camp.getDisplay()).setAmount(campEnabledRoles).setName(camp.getColor() + "§l" + camp.getName())
                    .setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new EditRolesCamp(gameEngine, camp, ModuleMenu.this));
        }
    }

    private class RolesTimerButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return getRolesTimerItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new RolesTimerMenu(gameEngine, ModuleMenu.this));
        }
    }

    @RequiredArgsConstructor
    private class ViewOtherCampsButton extends Button {
        private final List<Camp> otherCamps;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            lore.add("§7Permet de voir la liste de tous");
            lore.add("§7les autres rôles non listés.");
            lore.add(" ");
            lore.add("§8┃ Camps:");
            for (Camp camp : gameEngine.getModuleHandler().getCurrentModule().getCamps()) {
                int enabledRoles = (int) gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles(camp).stream()
                        .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                        .count();
                int totalRoles = (int) gameEngine.getModuleHandler().getCurrentModule().getRoles().stream()
                        .filter(quickRoleInfo -> quickRoleInfo.getCamp().equals(camp))
                        .count();
                lore.add(" §8» " + camp.getColor() + camp.getName() + "§8: §7" + enabledRoles + "§8/§7" + totalRoles);
            }
            lore.add(" ");
            lore.add("§8┃ Informations:");
            int enabledRoles = gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles().size();
            int allRoles = gameEngine.getModuleHandler().getCurrentModule().getRoles().size();
            lore.add(" §8» §7Rôles activés: §a§l" + enabledRoles + "§a/§a§l" + allRoles);
            lore.add(" §8» §7Joueurs: §a§l" + gameEngine.getGameHandler().getPlayers().size() + "§a/§a§l" +
                    gameEngine.getGameHandler().getGameConfiguration().getSlots());
            lore.add(" ");
            lore.add(CC.CLICK_ME);

            int otherCampsEnabledRoles = (int) gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles().stream()
                    .filter(info -> otherCamps.contains(info.getCamp()))
                    .count();

            return new ItemBuilder(Material.INK_SACK).setDurability(14).setAmount(otherCampsEnabledRoles).setName("§6§lAutres Rôles")
                    .setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new EditRolesCamp(gameEngine, otherCamps, ModuleMenu.this));
        }
    }
}
