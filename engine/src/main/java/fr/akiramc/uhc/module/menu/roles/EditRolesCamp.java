package fr.akiramc.uhc.module.menu.roles;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class EditRolesCamp extends PaginatedMenu {
    private final GameEngine gameEngine;

    private final List<Camp> camp;
    private final Menu oldMenu;

    public EditRolesCamp(GameEngine gameEngine, Camp camp, Menu oldMenu) {
        this.gameEngine = gameEngine;
        this.camp = Collections.singletonList(camp);
        this.oldMenu = oldMenu;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        if (camp.size() == 1) {
            return "Rôles " + camp.get(0).getName();
        } else {
            return "Autre Rôles";
        }
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        return Map.of(4, new Button() {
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
                    lore.add(" §8» " + camp.getColor() + camp.getName() + " §f§l" + enabledRoles + "§f/" + totalRoles);
                }
                lore.add(" ");
                lore.add("§8┃ Informations:");
                int enabledRoles = gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles().size();
                int allRoles = gameEngine.getModuleHandler().getCurrentModule().getRoles().size();
                lore.add(" §8» §7Rôles activés: §a§l" + enabledRoles + "§a/§a" + allRoles);
                lore.add(" §8» §7Joueurs: §a§l" + gameEngine.getGameHandler().getPlayers().size() + "§a/§a" +
                        gameEngine.getGameHandler().getGameConfiguration().getSlots());

                return new ItemBuilder(Heads.INFO.createItemStack(player)).setName("§6§lInformations").setLore(lore).toItemStack();
            }
        });
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<QuickRoleInfo> roles = gameEngine.getModuleHandler().getCurrentModule().getRoles()
                .stream().sorted(Comparator.comparing(QuickRoleInfo::getName)).toList();

        for (QuickRoleInfo role : roles) {
            if (camp.contains(role.getCamp())) {
                buttons.put(buttons.size(), new EditRoleButton(role));
            }
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class EditRoleButton extends Button {
        private final QuickRoleInfo role;

        @Override
        public ItemStack getItem(Player player) {
            int count = gameEngine.getGameHandler().getGameConfiguration().getEnabledRolesCount(role);
            return new ItemBuilder(Material.STAINED_CLAY).setDurability(count > 0 ? 5 : 14).hideItemFlags()
                    .setName((count > 0 ? "§a" : "§c") + "§l" + role.getName()).setLore(
                            "§7Permet d'activer ou de désactiver",
                            "§7ce rôle de la composition."
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();
            if (gameConfiguration.getEnabledRoles().contains(role)) {
                gameConfiguration.removeEnabledRole(role);
            } else {
                gameConfiguration.addEnabledRole(role);
            }
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    @Override
    public int getGlassColor() {
        Camp camp = this.camp.get(0);
        return switch (camp.getColor()) {
            case BLACK -> 15;
            case DARK_BLUE, BLUE -> 11;
            case DARK_GREEN -> 13;
            case DARK_AQUA -> 9;
            case DARK_RED, RED -> 14;
            case DARK_PURPLE -> 10;
            case GOLD -> 1;
            case GRAY -> 8;
            case DARK_GRAY -> 7;
            case GREEN -> 5;
            case AQUA -> 3;
            case LIGHT_PURPLE -> 2;
            case YELLOW -> 4;
            default -> 0;
        };
    }
}
