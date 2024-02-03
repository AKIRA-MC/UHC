package fr.akiramc.uhc.game.configuration.menu.staff;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.log.AbstractLog;
import fr.akiramc.uhc.log.LogProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class LogMenu extends PaginatedMenu {
    private final GameEngine gameEngine;

    private final GameProfile gameProfile;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Logs de " + gameProfile.getName();
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        LogProfile targetProfile = gameEngine.getLogHandler().getLogProfile(gameProfile.getUniqueId());

        if (targetProfile == null) {
            return buttons;
        }

        if (targetProfile.getLogs().isEmpty()) {
            return buttons;
        }

        for (AbstractLog log : targetProfile.getLogs().stream().sorted(Comparator.comparingLong(AbstractLog::getTime).reversed()).toList()) {
            buttons.put(buttons.size(), new LogButton(log));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        LogProfile targetProfile = gameEngine.getLogHandler().getLogProfile(gameProfile.getUniqueId());

        if (targetProfile == null) {
            return buttons;
        }

        if (targetProfile.getLogs().isEmpty()) {
            buttons.put(22, new EmptyButton());
        }

        return buttons;
    }

    private class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucune Log").setLore(
                    "§cIl semblerait qu'il n'y ai aucune",
                    "§clog à afficher"
            ).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private class LogButton extends Button {

        private final AbstractLog log;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(log.getDisplay());
            builder.setName("§6§l" + log.getLogId().toString().substring(0, 8));

            List<String> lore = new ArrayList<>(List.of(
                    " ",
                    "§8┃ §7Informations :",
                    " §8» §7Durée : " + TimeUtil.niceTimeOM(log.getTime())
            ));

            if (!log.getPlaceholders().isEmpty()) {
                lore.add(" ");
                lore.add("§8┃ §7Placeholders :");
                for (AbstractLog.PlaceholderLogValue placeholder : log.getPlaceholders()) {
                    lore.add(" §8» §7" + placeholder.getName() + " : " + placeholder.getValue());
                }
            }
            lore.add(" ");
            builder.setLore(lore);
            return builder.toItemStack();
        }
    }
}
