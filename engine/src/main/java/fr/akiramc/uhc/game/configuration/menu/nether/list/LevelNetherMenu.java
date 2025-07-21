package fr.akiramc.uhc.game.configuration.menu.nether.list;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.menu.pagination.reduced.ReducedPaginatedMenu;
import fr.akiramc.bukkit.util.EffectUtils;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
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
public class LevelNetherMenu extends ReducedPaginatedMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Configuration des niveaux";
    }

    @Override
    public boolean hasHeader() {
        return false;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();
        ConfigurationNether nether = gameConfiguration.getNether();

        for (Map.Entry<PotionType, Integer> entry : nether.getLevelPotions().entrySet()) {
            PotionType potionType = entry.getKey();
            int level = entry.getValue();

            buttons.put(buttons.size(), new PotionButton(nether, potionType, level));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private static class PotionButton extends Button {
        private final ConfigurationNether nether;
        private final PotionType potionType;
        private final int level;

        @Override
        public ItemStack getItem(Player player) {
            String potionName = EffectUtils.TYPE_TO_NAME.get(potionType.getEffectType());
            Potion potion = new Potion(potionType, level <= 0 ? 1 : level);
            potion.setSplash(nether.isSplashEnabled(potionType));

            ItemBuilder builder = new ItemBuilder(potion.toItemStack(level));
            builder.hideItemFlags();
            builder.setName("§6§l" + potionName);

            List<String> lore = List.of(
                    "§7Permet de §achanger§7 le",
                    "§bniveau§7 de cette potion.",
                    " ",
                    " §a▪ §fNiveau: §a" + (level <= 0 ? "§cDésactivé" : "§a" + level + " §8(§a" + potionType.getMaxLevel() + "§8)"),
                    " ",
                    "§6§l» §eCliquez-ici pour changer"
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (clickType.isLeftClick()) {
                nether.updatePotionLevel(potionType, 1);
            } else if (clickType.isRightClick()) {
                nether.updatePotionLevel(potionType, -1);
            }

            Button.playNeutral(player);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
