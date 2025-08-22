package fr.akiramc.uhc.module.menu.roles;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.role.LootBoxRole;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.utils.ColorUtils;
import lombok.RequiredArgsConstructor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class EditRolesCamp extends PaginatedMenu {
    private final GameEngine gameEngine;

    private final List<Camp> camps;
    private final Menu oldMenu;

    private final Profile profile;

    public EditRolesCamp(GameEngine gameEngine, Camp camps, Menu oldMenu, Profile profile) {
        this.gameEngine = gameEngine;
        this.camps = Collections.singletonList(camps);
        this.oldMenu = oldMenu;
        this.profile = profile;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        if (camps.size() == 1) {
            return "Rôles " + camps.get(0).getName();
        } else {
            return "Autre Rôles";
        }
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<QuickRoleInfo> roles = gameEngine.getModuleHandler().getCurrentModule().getRoles()
                .stream().sorted(Comparator.comparing(QuickRoleInfo::getName)).toList();
        for (QuickRoleInfo role : roles) {
            LootBoxRole lootBoxRole = Arrays.stream(LootBoxRole.values()).filter(lootBoxRole1 -> lootBoxRole1.getName().equals(role.getName())).findFirst().orElse(null);
            boolean unlockedRole = lootBoxRole == null || profile.getUnlockedRoles().contains(lootBoxRole.getName()) || lootBoxRole.isDefaultUnlocked();
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile.getRanks().hasPermission(17)) {
                unlockedRole = true;
            }

            if (camps.contains(role.getCamp())) {
                buttons.put(buttons.size(), new EditRoleButton(role, unlockedRole));
            }
        }

        return buttons;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @RequiredArgsConstructor
    private class EditRoleButton extends Button {
        private final QuickRoleInfo role;
        private final boolean unlockedRole;

        @Override
        public ItemStack getItem(Player player) {
            if (!unlockedRole) {
                // mettre que le role est pas débloqué
                return new ItemBuilder(Material.BARRIER).setName("§7§l" + role.getName()).setLore(
                        "§7Vous n'avez pas encore débloqué",
                        "§7ce rôle. Vous pouvez le débloquer",
                        "§7en achetant des lootboxes.",
                        " ",
                        "§6§l» §eUtilisez la commande /shop"
                ).toItemStack();
            }

            int count = gameEngine.getGameHandler().getGameConfiguration().getEnabledRolesCount(role);
            DyeColor color = ColorUtils.getDyeByColor(role.getCamp().getColor());
            return new ItemBuilder(Material.INK_SACK, count).setDurability(count > 0 ? color.getDyeData() : 8).hideItemFlags()
                    .setName((count > 0 ? role.getCamp().getColor().toString() : "§7") + "§l" + role.getName()).setLore(
                            "§7Permet d'activer ou de désactiver",
                            "§7ce rôle de la composition.",
                            " ",
                            "§6§l» §eCliquez-ici pour " + (count > 0 ? "désactiver" : "activer")
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();

            if (!unlockedRole) {
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
                return;
            }

            if (role.getMaxAmount() > 1 || role.getMaxAmount() == -1) {
                int count = gameConfiguration.getEnabledRolesCount(role);

                if (clickType == ClickType.LEFT && (count < role.getMaxAmount() || role.getMaxAmount() == -1)) {
                    gameConfiguration.addEnabledRole(role);
                } else if (clickType == ClickType.RIGHT && count > 0) {
                    gameConfiguration.removeEnabledRole(role);
                }

            } else {
                if (gameConfiguration.getEnabledRoles().contains(role)) {
                    gameConfiguration.removeEnabledRole(role);
                } else {
                    gameConfiguration.addEnabledRole(role);
                }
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
        Camp camp = this.camps.get(0);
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
