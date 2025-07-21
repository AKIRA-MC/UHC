package fr.akiramc.uhc.game.configuration.menu.team;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.configuration.list.ConfigurationTeams;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.game.team.EngineTeamHandler;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class TeamManageMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return "Gestion des équipes";
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        EngineGameHandler gameHandler = gameEngine.getGameHandler();
        GameConfiguration configuration = gameHandler.getGameConfiguration();
        ConfigurationTeams configurationTeams = configuration.getTeams();

        Module module = gameEngine.getModuleHandler().getCurrentModule();

        int i = 13;

        buttons.put(11, new ViewButton(configurationTeams, gameHandler.getTeamHandler()));
        buttons.put(12, new InventoryButton(configurationTeams));
        if (!module.isForcedTeam()) {
            buttons.put(i++, new SizeButton(configurationTeams, gameHandler.getTeamHandler()));
        }
        buttons.put(module.isForcedTeam() ? 14 : i++, new FriendlyFireButton(configurationTeams));
        if (!module.isForcedTeam()) {
            buttons.put(i, new RandomTeamsButton(configurationTeams, gameHandler.getTeamHandler()));
        }
        buttons.put(22, new BackButton(oldMenu));

        return buttons;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @RequiredArgsConstructor
    private class ViewButton extends Button {
        private final ConfigurationTeams configuration;
        private final EngineTeamHandler teamHandler;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.EYE_OF_ENDER);
            builder.setName("§6§lAffichage des équipes");

            List<String> lore = List.of(
                    "§7Permet de §echanger",
                    "§7l'affichage des §béquipes§7.",
                    " ",
                    " §8▪ " + (configuration.getTeamView() == ConfigurationTeams.TeamView.NONE ? "§a" : "§7") + ConfigurationTeams.TeamView.NONE.getName(),
                    " §8▪ " + (configuration.getTeamView() == ConfigurationTeams.TeamView.ACTION_BAR ? "§a" : "§7") + ConfigurationTeams.TeamView.ACTION_BAR.getName(),
                    " §8▪ " + (configuration.getTeamView() == ConfigurationTeams.TeamView.LUNAR_CLIENT ? "§a" : "§7") + ConfigurationTeams.TeamView.LUNAR_CLIENT.getName(),
                    " §8▪ " + (configuration.getTeamView() == ConfigurationTeams.TeamView.BOTH ? "§a" : "§7") + ConfigurationTeams.TeamView.BOTH.getName(),
                    " ",
                    CC.CLICK_ME
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            configuration.setTeamView(configuration.getTeamView().next());
        }
    }


    @RequiredArgsConstructor
    private class SizeButton extends Button {

        private final ConfigurationTeams configuration;
        private final EngineTeamHandler teamHandler;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SADDLE);
            builder.setName("§6§lTaille des équipes");

            List<String> lore = List.of(
                    "§7Permet de §echanger §7la",
                    "§7taille des §béquipes§7.",
                    " ",
                    " §e▪ §fTaille: §e" + (configuration.getTeamSize() <= 1 ? "FFA" : "To" + configuration.getTeamSize()),
                    " ",
                    CC.CLICK_ME
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (gameEngine.getGameHandler().getGameState() != GameState.WAITING) {
                return;
            }

            if (clickType.isLeftClick()) {
                configuration.setTeamSize(configuration.getTeamSize() + 1);
            } else if (clickType.isRightClick()) {
                configuration.setTeamSize(Math.max(1, configuration.getTeamSize() - 1));
            }

            teamHandler.refreshTeams();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    @RequiredArgsConstructor
    private static class FriendlyFireButton extends Button {
        private final ConfigurationTeams configuration;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.DIAMOND_SWORD);
            builder.setName("§6§lFriendly Fire");

            List<String> lore = List.of(
                    "§7Permet de §echanger §7le",
                    "§7friendly fire des §béquipes§7.",
                    " ",
                    " §6▪ §fStatut: " + (configuration.isFriendlyFire() ? "§aActivé" : "§cDésactivé"),
                    " ",
                    CC.CLICK_ME
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            configuration.setFriendlyFire(!configuration.isFriendlyFire());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    @RequiredArgsConstructor
    private class InventoryButton extends Button {
        private final ConfigurationTeams configuration;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.CHEST);
            builder.setName("§6§lTeam Inventory");

            List<String> lore = List.of(
                    "§7Permet de §echanger §7si les",
                    "§7teams ont un §binventaire§7.",
                    " ",
                    " §6▪ §fStatut: " + (configuration.isInventory() ? "§aActivé" : "§cDésactivé"),
                    " ",
                    CC.CLICK_ME
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            configuration.setInventory(!configuration.isInventory());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    @RequiredArgsConstructor
    private class RandomTeamsButton extends Button {
        private final ConfigurationTeams configuration;
        private final EngineTeamHandler teamHandler;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.NAME_TAG);
            builder.setName("§6§lEquipes aléatoires");

            List<String> lore = List.of(
                    "§7Permet de §echanger §7si les",
                    "§7teams sont §baléatoires§7 ou",
                    "§7non.",
                    " ",
                    " §6▪ §fStatut: " + (configuration.isRandomTeams() ? "§cRandom" : "§aChosen"),
                    " ",
                    CC.CLICK_ME
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (gameEngine.getGameHandler().getGameState() != GameState.WAITING) {
                return;
            }

            configuration.setRandomTeams(!configuration.isRandomTeams());
            teamHandler.refreshTeams();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
