package fr.akiramc.uhc.game.configuration.menu.nether;

import com.hazelcast.map.IMap;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.EffectUtils;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.configuration.list.ConfigurationNether;
import fr.akiramc.uhc.game.configuration.menu.nether.list.LevelNetherMenu;
import fr.akiramc.uhc.game.configuration.menu.nether.list.SplashPotionMenu;
import fr.akiramc.uhc.module.Module;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class NetherConfigurationMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return "Configuration du Nether";
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();
        ConfigurationNether nether = gameConfiguration.getNether();

        buttons.put(12, new LevelButton());
        buttons.put(13, new NetherButton(nether));
        buttons.put(14, new SplashButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    private class LevelButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.POTION);
            builder.setName("§6§lNiveaux des potions");

            ConfigurationNether nether = gameEngine.getGameHandler().getGameConfiguration().getNether();

            List<String> lore = new ArrayList<>(List.of(
                    "§7Permet de changer les niveaux",
                    "§7des potions",
                    " "
            ));

            for (Map.Entry<PotionType, Integer> entry : nether.getLevelPotions().entrySet()) {
                PotionType potionType = entry.getKey();
                int level = entry.getValue();


                String potionName = EffectUtils.TYPE_TO_NAME.get(potionType.getEffectType());
                lore.add(" §6▪ §f" + potionName + ": " + (level == 0 ? "§cDésactivé" : "§aNiveau " + level));
            }


            lore.add(" ");
            lore.add(CC.CLICK_ME);

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new LevelNetherMenu(gameEngine, NetherConfigurationMenu.this));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class SplashButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            Potion potion = new Potion(PotionType.SPEED);
            potion.setSplash(true);

            ConfigurationNether nether = gameEngine.getGameHandler().getGameConfiguration().getNether();

            ItemBuilder builder = new ItemBuilder(potion.toItemStack(1));
            builder.hideItemFlags();
            builder.setName("§6§lPotions de Splash");

            List<String> lore = new ArrayList<>(List.of(
                    "§7Permet de configurer les",
                    "§7potions de splash.",
                    " "
            ));

            for (Map.Entry<PotionType, Boolean> entry : nether.getSplashPotions().entrySet()) {
                PotionType potionType = entry.getKey();
                boolean splash = entry.getValue();
                int level = nether.getLevelPotions().get(potionType);

                String potionName = EffectUtils.TYPE_TO_NAME.get(potionType.getEffectType());

                lore.add(" §6▪ §f" + potionName + ": " + (level == 0 ? "§cDésactivé" : splash ? "§aActivé" : "§cDésactivé"));
            }

            lore.add(" ");
            lore.add(CC.CLICK_ME);

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new SplashPotionMenu(gameEngine, NetherConfigurationMenu.this));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    @RequiredArgsConstructor
    private static class NetherButton extends Button {
        private final ConfigurationNether nether;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.NETHERRACK);
            builder.setName("§6§lNether");

            List<String> lore = List.of(
                    "§7Permet d'§aactiver §7ou",
                    "§7de §cdésactiver §7le Nether.",
                    " ",
                    " §6▪ §fNether : " + (nether.hasNether() ? "§aActivé" : "§cDésactivé"),
                    " ",
                    "§6§l» §eCliquez-ici pour changer"
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            nether.setNether(!nether.hasNether());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
