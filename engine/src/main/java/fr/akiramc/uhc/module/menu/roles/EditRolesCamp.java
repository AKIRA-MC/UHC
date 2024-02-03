package fr.akiramc.uhc.module.menu.roles;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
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
    public String getPrePaginatedTitle(Player p0) {
        if (camp.size() == 1) {
            return "Rôles du camp " + camp.get(0).getName();
        } else {
            return "Rôles des camps";
        }
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        return Map.of(4, new Button() {
            @Override
            public ItemStack getItem(Player player) {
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

                return new ItemBuilder(Material.REDSTONE_TORCH_ON).setName("§c§lInformations").setLore(lore).hideItemFlags()
                        .addEnchant(Enchantment.DURABILITY, 1).toItemStack();
            }
        });
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (QuickRoleInfo role : gameEngine.getModuleHandler().getCurrentModule().getRoles()) {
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
        public ItemStack getItem(Player p0) {
            int count = gameEngine.getGameHandler().getGameConfiguration().getEnabledRolesCount(role);
            return new ItemBuilder(Material.INK_SACK).setDurability(count > 0 ? 10 : 8).setAmount(count)
                    .hideItemFlags().setName(role.getCamp().getColor() + role.getName()).setLore(
                            "§fPermet d'§aajouter §fou de §cretirer§fun",
                            "§frôle pour la partie.",
                            "",
                            " §8» §fNombre : §a" + count,
                            "",
                            "§6§l» §eClic gauche pour ajouter",
                            "§6§l» §eClic droit pour retirer"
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
