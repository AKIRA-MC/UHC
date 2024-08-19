package fr.akiramc.uhc.module.menu.roles;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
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
                    lore.add(" §8» " + camp.getColor() + camp.getName() + "§8: §7" + enabledRoles + "§8/§7" + totalRoles);
                }
                lore.add(" ");
                lore.add("§8┃ Informations:");
                int enabledRoles = gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles().size();
                int allRoles = gameEngine.getModuleHandler().getCurrentModule().getRoles().size();
                lore.add(" §8» §7Rôles activés: §a§l" + enabledRoles + "§a/§a§l" + allRoles);
                lore.add(" §8» §7Joueurs: §a§l" + gameEngine.getGameHandler().getPlayers().size() + "§a/§a§l" +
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
            return new ItemBuilder(Material.INK_SACK).setDurability(count > 0 ? 10 : 8).setAmount(count)
                    .hideItemFlags().setName(role.getCamp().getColor() + role.getName()).setLore(
                            "§7Permet de définir le nombre",
                            "§7de joueurs qui auront ce rôle.",
                            "",
                            " §8» §7Quantité: §a" + count,
                            "",
                            "§f§l» §eClic-gauche: §aAjouter",
                            "§f§l» §eClick-droit: §cRetirer"
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (clickType == ClickType.LEFT) {
                gameEngine.getGameHandler().getGameConfiguration().addEnabledRole(role);
            } else if (clickType == ClickType.RIGHT) {
                gameEngine.getGameHandler().getGameConfiguration().removeEnabledRole(role);
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
