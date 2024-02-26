package fr.akiramc.uhc.game.configuration.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.configuration.list.ConfigurationEnchantments;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class EnchantmentLimitMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public String getTitle(Player p0) {
        return "Limites d'Enchantements";
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(11, new PowerLimitButton());
        buttons.put(12, new IronProtectionLimit());
        buttons.put(13, new DiamondProtectionLimit());
        buttons.put(14, new IronSharpnessLimit());
        buttons.put(15, new DiamondSharpnessLimit());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    private class PowerLimitButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BOW).setName("§6§lPower")
                    .setAmount(gameEngine.getGameHandler().getGameConfiguration().getEnchantments().getPowerLimit()).setLore(
                            "§7Permet de définir la §alimite",
                            "§7de l'enchantement §bpower§7.",
                            "",
                            " §8» §7Limite: §a" + gameEngine.getGameHandler().getGameConfiguration().getEnchantments().getPowerLimit(),
                            "",
                            "§f§l» §eCliquez-ici pour modifier"
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();

            if (gameConfiguration.getEnchantments().getPowerLimit() >= 5) {
                gameConfiguration.getEnchantments().setPowerLimit(1);
            } else {
                gameConfiguration.getEnchantments().setPowerLimit(gameConfiguration.getEnchantments().getPowerLimit() + 1);
            }
        }
    }

    private class IronProtectionLimit extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.IRON_CHESTPLATE).setName("§e§lIron Protection")
                    .setAmount(gameEngine.getGameHandler().getGameConfiguration().getEnchantments().getIronProtectionLimit()).setLore(
                            "§fPermet de définir la §alimite §fde",
                            "§fl'enchantement §aprotection §fsur",
                            "§fle §afer.",
                            "§ffer.",
                            "",
                            " §8» §7Limite: §a" + gameEngine.getGameHandler().getGameConfiguration().getEnchantments().getIronProtectionLimit(),
                            "",
                            "§f§l» §eCliquez-ici pour modifier"
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();

            if (gameConfiguration.getEnchantments().getIronProtectionLimit() >= 4) {
                gameConfiguration.getEnchantments().setIronProtectionLimit(1);
            } else {
                gameConfiguration.getEnchantments().setIronProtectionLimit(gameConfiguration.getEnchantments().getIronProtectionLimit() + 1);
            }
        }
    }

    private class DiamondProtectionLimit extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.DIAMOND_CHESTPLATE).setName("§e§lDiamond Protection")
                    .setAmount(gameEngine.getGameHandler().getGameConfiguration().getEnchantments().getDiamondProtectionLimit()).setLore(
                            "§fPermet de définir la §alimite",
                            "§fl'enchantement §aprotection §fsur",
                            "§fle §bdiamant.",
                            "§fdiamant.",
                            "",
                            " §8» §7Limite: §a" + gameEngine.getGameHandler().getGameConfiguration().getEnchantments().getDiamondProtectionLimit(),
                            "",
                            "§f§l» §eCliquez-ici pour modifier"
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();
            ConfigurationEnchantments enchantments = gameConfiguration.getEnchantments();

            if (enchantments.getDiamondProtectionLimit() >= 4) {
                enchantments.setDiamondProtectionLimit(1);
            } else {
                enchantments.setDiamondProtectionLimit(enchantments.getDiamondProtectionLimit() + 1);
            }
        }
    }

    private class IronSharpnessLimit extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.IRON_SWORD).setName("§e§lIron Sharpness")
                    .setAmount(gameEngine.getGameHandler().getGameConfiguration().getEnchantments().getIronSharpnessLimit()).setLore(
                            "§fPermet de définir la §alimite §fde",
                            "§fl'enchantement §asharpness §fsur",
                            "§fle §afer.",
                            "§ffer.",
                            "",
                            " §8» §7Limite: §a" + gameEngine.getGameHandler().getGameConfiguration().getEnchantments().getIronSharpnessLimit(),
                            "",
                            "§f§l» §eCliquez-ici pour modifier"
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();

            if (gameConfiguration.getEnchantments().getIronSharpnessLimit() >= 5) {
                gameConfiguration.getEnchantments().setIronSharpnessLimit(1);
            } else {
                gameConfiguration.getEnchantments().setIronSharpnessLimit(gameConfiguration.getEnchantments().getIronSharpnessLimit() + 1);
            }
        }
    }

    private class DiamondSharpnessLimit extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.DIAMOND_SWORD).setName("§e§lDiamond Sharpness")
                    .setAmount(gameEngine.getGameHandler().getGameConfiguration().getEnchantments().getDiamondSharpnessLimit()).setLore(
                            "§fPermet de définir la §alimite",
                            "§fl'enchantement §asharpness §fsur",
                            "§fle §bdiamant.",
                            "§fdiamant.",
                            "",
                            " §8» §7Limite: §a" + gameEngine.getGameHandler().getGameConfiguration().getEnchantments().getDiamondSharpnessLimit(),
                            "",
                            "§f§l» §eCliquez-ici pour modifier"
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();

            if (gameConfiguration.getEnchantments().getDiamondSharpnessLimit() >= 5) {
                gameConfiguration.getEnchantments().setDiamondSharpnessLimit(1);
            } else {
                gameConfiguration.getEnchantments().setDiamondSharpnessLimit(gameConfiguration.getEnchantments().getDiamondSharpnessLimit() + 1);
            }
        }
    }
}
