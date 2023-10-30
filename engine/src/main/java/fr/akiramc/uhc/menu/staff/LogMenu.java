package fr.akiramc.uhc.menu.staff;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.log.AbstractGameProfileLog;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class LogMenu extends PaginatedMenu {

    private final Player target;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Logs de " + target.getName();
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        GameProfile targetProfile = GameAPI.getProfileHandler().getProfile(target);

        if(targetProfile.getLogs().isEmpty()) {
            return buttons;
        }

        for(AbstractGameProfileLog log : targetProfile.getLogs().stream().sorted(Comparator.comparingLong(AbstractGameProfileLog::getTime).reversed()).toList()) {
            buttons.put(buttons.size(), new LogButton(log));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = super.getGlobalButtons(player);
        GameProfile targetProfile = GameAPI.getProfileHandler().getProfile(target);

        if(targetProfile.getLogs().isEmpty()) {
            buttons.put(22, new EmptyButton());
        }

        return buttons;
    }

    private static class EmptyButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BARRIER).setName("§c§lAucune Log").setLore(
                    "§cIl semblerait qu'il n'y ai aucune",
                    "§clog à afficher"
            ).toItemStack();
        }
    }

    @RequiredArgsConstructor
    private static class LogButton extends Button {

        private final AbstractGameProfileLog log;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(log.getDisplay());
            builder.setName("§6§l" + log.getLogId().toString().substring(0, 8));

            List<String> lore = new ArrayList<>(List.of(
                    " ",
                    "§8┃ §7Informations :",
                    " §8» §7Durée : " + TimeUtil.niceTimeOM(log.getTime())
            ));

            if(!log.getPlaceholders().isEmpty()){
                lore.add(" ");
                lore.add("§8┃ §7Placeholders :");
                for (AbstractGameProfileLog.PlaceholderLogValue placeholder : log.getPlaceholders()) {
                    lore.add(" §8» §7" + placeholder.getName() + " : " + placeholder.getValue());
                }
            }
            lore.add(" ");
            builder.setLore(lore);
            return builder.toItemStack();
        }
    }
}
