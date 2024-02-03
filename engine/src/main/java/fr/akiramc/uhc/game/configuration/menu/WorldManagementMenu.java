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
                "§fPermet de §aconfigurer §fle taux",
                "§fd'XP.",
                "",
                " §8» §fTaux actuel : §a" + (gameEngine.getGameHandler().getGameConfiguration().getRates().getExperienceRate() - 100) + "%",
                "",
                CC.CLICK_ME
        );
    }

    @Override
    public int getGlassColor() {
        return 8;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(13, new RateChangeButton());
        buttons.put(21, new CleanCenterButton());
        buttons.put(22, new TeleportToWorldButton());
        buttons.put(23, new StartGenerationButton());

        if (oldMenu != null) {
            buttons.put(40, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player paramPlayer) {
        return "Configuration du monde";
    }

    private class TeleportToWorldButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.COMPASS).setName("§e§lSe téléporter").setLore(
                    "§fPermet de se §ateleporter §fau monde.",
                    "",
                    "§6§l» §eCliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            gameEngine.getWorldHandler().teleportToWorld(player);
        }
    }

    private class StartGenerationButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Heads.VALIDATE.toItemStack()).setName("§e§lGénérer le monde").setLore(
                    "§fPermet de §agénérer §fle monde.",
                    "",
                    "§8» " + (gameEngine.getWorldHandler().getCurrentStatus() == WorldConfigurationStatus.NOT_GENERATED ? "§e" : "§c§m") +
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
            return new ItemBuilder(Material.NETHER_STAR).setName("§e§lNettoyer le Centre").setLore(
                    "§fPermet de §anettoyer §fle centre du monde en",
                    "§fsupprimant les §erivieres§f et les §elacs§f.",
                    "",
                    "§6§l» " + (gameEngine.getWorldHandler().getCurrentStatus() == WorldConfigurationStatus.GENERATED ? "§e" : "§c§m") +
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
        public ItemStack getItem(Player p0) {
            return getRateItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ExperienceRateMenu(gameEngine, WorldManagementMenu.this));
        }
    }
}
