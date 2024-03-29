package fr.akiramc.uhc.game.configuration.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.menu.rates.list.ExperienceRateMenu;
import fr.akiramc.uhc.world.WorldConfigurationStatus;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class WorldManagementMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    public static ItemBuilder getRateItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.APPLE).setName("§c§LBoost d'XP").setLore(
                "§7Permet de §aconfigurer §7le taux",
                "§7d'XP.",
                "",
                " §8» §7Taux actuel: §a" + (gameEngine.getGameHandler().getGameConfiguration().getRates().getExperienceRate() - 100) + "%",
                "",
                CC.CLICK_ME
        );
    }

    @Override
    public int getGlassColor() {
        return 15;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

//        buttons.put(13, new RateChangeButton());
        buttons.put(12, new CleanCenterButton());
        buttons.put(13, new TeleportToWorldButton());
        buttons.put(14, new StartGenerationButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return "Configuration du monde";
    }

    private class TeleportToWorldButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.COMPASS).setName("§6§lSe téléporter").setLore(
                    "§7Permet de se téléporter au",
                    "§7centre du monde.",
                    "",
                    "§f§l» §eCliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            gameEngine.getWorldHandler().teleportToWorld(player);
        }
    }

    private class StartGenerationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.WORLD_2.createItemStack(player)).setName("§a§lGénérer le monde").setLore(
                    "§7Permet de lancer la génération",
                    "§7du monde.",
                    "",
                    (gameEngine.getWorldHandler().getCurrentStatus() == WorldConfigurationStatus.NOT_GENERATED ? "§f§l» §e" : "§4§l» §c§m") +
                            "Cliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            gameEngine.getWorldHandler().generateWorld(player);
        }
    }

    private class CleanCenterButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.NETHER_STAR).setName("§6§lNettoyer le Centre").setLore(
                    "§7Permet de §bnettoyer §7le centre",
                    "§7du monde en supprimant les",
                    "§7rivières, lacs, etc.",
                    "",
                    (gameEngine.getWorldHandler().getCurrentStatus() == WorldConfigurationStatus.GENERATED ? "§f§l» §e" : "§4§l» §c§m") +
                            "Cliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            gameEngine.getWorldHandler().cleanCenter(player);
        }
    }

    private class RateChangeButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return getRateItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ExperienceRateMenu(gameEngine, WorldManagementMenu.this));
        }
    }
}
