package fr.akiramc.uhc.game.configuration.menu.limit;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.menu.limit.list.DiamondOreLimitMenu;
import fr.akiramc.uhc.game.configuration.menu.limit.list.GoldOreLimitMenu;
import fr.akiramc.uhc.game.configuration.menu.limit.list.IronOreLimitMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class OreLimitMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return getDiamondItem(gameEngine).toItemStack();
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
                BukkitAPI.getMenuHandler().openMenu(player, new DiamondOreLimitMenu(gameEngine, OreLimitMenu.this));
            }
        });
        buttons.put(13, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return getGoldItem(gameEngine).toItemStack();
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
                BukkitAPI.getMenuHandler().openMenu(player, new GoldOreLimitMenu(gameEngine, OreLimitMenu.this));
            }
        });
        buttons.put(14, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return getIronItem(gameEngine).toItemStack();
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
                BukkitAPI.getMenuHandler().openMenu(player, new IronOreLimitMenu(gameEngine, OreLimitMenu.this));
            }
        });

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return "Limite des minerais";
    }

    public static ItemBuilder getDiamondItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.DIAMOND_ORE).setAmount(gameEngine.getGameHandler().getGameConfiguration().getLimits().getDiamondLimit())
                .setName("§b§lDiamant").setLore(
                        "§7Permet de définir la §alimite",
                        "§7des §bdiamants§7.",
                        "",
                        " §8» §7Limite: §a" + gameEngine.getGameHandler().getGameConfiguration().getLimits().getDiamondLimit(),
                        "",
                        CC.CLICK_ME
                );
    }

    public static ItemBuilder getGoldItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.GOLD_ORE).setAmount(gameEngine.getGameHandler().getGameConfiguration().getLimits().getGoldLimit())
                .setName("§e§lOr").setLore(
                        "§7Permet de définir la §alimite",
                        "§7de l'§eor§7.",
                        "",
                        " §8» §7Limite: §a" + gameEngine.getGameHandler().getGameConfiguration().getLimits().getGoldLimit(),
                        "",
                        CC.CLICK_ME
                );
    }

    public static ItemBuilder getIronItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.IRON_ORE).setAmount(gameEngine.getGameHandler().getGameConfiguration().getLimits().getIronLimit())
                .setName("§7§lFer").setLore(
                        "§7Permet de définir la §alimite",
                        "§7de fer.",
                        "",
                        " §8» §7Limite: §a" + gameEngine.getGameHandler().getGameConfiguration().getLimits().getIronLimit(),
                        "",
                        CC.CLICK_ME
                );
    }
}
