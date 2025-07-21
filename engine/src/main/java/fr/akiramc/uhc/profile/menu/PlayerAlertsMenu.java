package fr.akiramc.uhc.profile.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.Alert;
import fr.akiramc.uhc.profile.info.alert.ProfileAlert;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class PlayerAlertsMenu extends PaginatedMenu {
    private final GameProfile gameProfile;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Alertes de " + gameProfile.getName();
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {

        ProfileAlert profileAlert = gameProfile.getAlert();

        if (profileAlert.getAlerts().isEmpty()) {
            return new HashMap<>();
        }

        Map<Integer, Button> buttons = new HashMap<>();

        for (Alert alert : profileAlert.getAlerts()) {
            buttons.put(buttons.size(), new AlertButton(alert));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        ProfileAlert profileAlert = gameProfile.getAlert();

        if (!profileAlert.getAlerts().isEmpty()) {
            return null;
        }

        return new HashMap<>() {{
            put(22, new EmptyButton());
        }};
    }

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucune Alerte").setLore(
                    "§7Il n'y a aucune alerte",
                    "§7à afficher"
            ).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private static class AlertButton extends Button {
        private final Alert alert;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(alert.getIcon());
            builder.setName("§6§l" + alert.getName());

            List<String> lore = new ArrayList<>(List.of(
                    " ",
                    "§6┃ §f§lInformations:",
                    " §e▪ §fDurée: §e" + TimeUtil.niceTimeOM(alert.getTime()),
                    " §e▪ §fActive: §e" + (alert.isActive() ? "§aOui" : "§cNon"),
                    " "
            ));

            Map<String, String> placeholders = alert.getVariables();

            if (placeholders != null && !placeholders.isEmpty()) {
                lore.add("§6┃ §f§lVariables:");
                for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                    String key = entry.getKey();
                    String value = entry.getValue();
                    lore.add(" §e▪ §f" + key + ": §e" + value);
                }
                lore.add(" ");
            }

            builder.setLore(lore);
            return builder.toItemStack();
        }
    }
}
