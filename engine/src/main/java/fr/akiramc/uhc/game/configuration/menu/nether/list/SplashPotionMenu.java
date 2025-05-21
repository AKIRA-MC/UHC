package fr.akiramc.uhc.game.configuration.menu.nether.list;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.menu.pagination.reduced.ReducedPaginatedMenu;
import fr.akiramc.bukkit.util.EffectUtils;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.list.ConfigurationNether;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class SplashPotionMenu extends ReducedPaginatedMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Configuration des splash";
    }

    @Override
    public boolean hasHeader() {
        return false;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        ConfigurationNether nether = gameEngine.getGameHandler().getGameConfiguration().getNether();
        for (Map.Entry<PotionType, Boolean> entry : nether.getSplashPotions().entrySet()) {
            PotionType potionType = entry.getKey();
            boolean splash = entry.getValue();

            buttons.put(buttons.size(), new SplashPotionButton(nether, potionType, splash));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private static class SplashPotionButton extends Button {
        private final ConfigurationNether nether;
        private final PotionType potionType;
        private final boolean splash;

        @Override
        public ItemStack getItem(Player player) {
            Potion potion = new Potion(potionType);
            potion.setSplash(splash);

            String potionName = EffectUtils.TYPE_TO_NAME.get(potionType.getEffectType());
            int level = nether.getLevelPotions().get(potionType);

            ItemBuilder builder = new ItemBuilder(potion.toItemStack(level));
            builder.hideItemFlags();
            builder.setName("§6§l" + potionName);


            List<String> lore = List.of(
                    "§7Permet d'§aactiver §7ou",
                    "§7de §cdesactiver §7les splash",
                    " ",
                    " §8» §7Splash: " + (splash ? "§aActivé" : "§cDésactivé"),
                    " ",
                    "§f§l» §eCliquez-ici pour changer"
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            nether.updatePotionSplash(potionType, !splash);

            Button.playNeutral(player);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
