package fr.akiramc.uhc.configuration.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.Configuration;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.state.GameState;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@AllArgsConstructor
public class ShowConfigurationsMenu extends PaginatedMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;
    private ConfigurationFilter configurationFilter;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Configurations";
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(38, new MyConfigurationsButton());
        buttons.put(39, new PublicConfigurationsButton());

        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        GameHandler gameHandler = gameEngine.getGameHandler();
        UUID host = gameHandler.getHost();

        if (host == null) {
            return buttons;
        }

        List<Configuration> configurations = new ArrayList<>();
        for (Configuration configuration : gameEngine.getConfigurationHandler().getSavedConfigurations()) {
            if (!configurationFilter.getPredicate().test(configuration, player) ||
                    !configuration.getModule().equals(gameEngine.getModuleHandler().getCurrentModule().getModeId())) {
                continue;
            }

            configurations.add(configuration);
        }

        configurations.stream().sorted(Comparator.comparingLong(Configuration::getCreatedAt).reversed()).forEach(savedConfiguration ->
                buttons.put(buttons.size(), new ConfigurationButton(savedConfiguration)));
        return buttons;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private class ConfigurationButton extends Button {
        private final Configuration configuration;

        @Override
        public ItemStack getItem(Player player) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            GameConfiguration gameConfiguration = configuration.getGameConfiguration();

            boolean canEdit = configuration.getAuthorId().equals(player.getUniqueId()) ||
                    profile.getRanks().hasPermission(RankWeight.RESP);

            List<String> lore = new ArrayList<>(Arrays.asList(
                    "",
                    "§6┃ §f§lInformations:",
                    " §e▪ §fAuteur: §e" + ClientAPI.getInstance().getProfileHandler().getUsername(configuration.getAuthorId()),
                    " §e▪ §fCréation: §e" + TimeUtil.formatDate(configuration.getCreatedAt()),
                    " §e▪ §fModification: §e" + TimeUtil.formatDate(configuration.getLastUpdate()),
                    " §e▪ §fPublic: §e" + (configuration.isPublicConfiguration() ? "Oui" : "Non"),
                    "",
                    "§6┃ §f§lConfiguration:",
                    " §e▪ §fSlots: §e" + gameConfiguration.getSlots(),
                    " §e▪ §fBordure: §e" + TimeUtil.niceTimeOM(gameConfiguration.getTimers().getBorderTimer()) +
                            " §8(§f±" + gameConfiguration.getBorder().getInitialBorder() + " §8)",
                    " §e▪ §fPvP: §e" + TimeUtil.niceTimeOM(gameConfiguration.getTimers().getPvPTimer()),
                    " §e▪ §fCycle: §e" + TimeUtil.niceTimeOM(gameConfiguration.getTimers().getCycleTimer()),
                    " ",
                    "§6┃ §f§lMode de jeu:",
                    " §a▪ §fAnnonce des rôles: §a" + TimeUtil.niceTimeOM(gameConfiguration.getTimers().getRolesTimer()),
                    " §a▪ §fRôles activés: §a" + gameConfiguration.getEnabledRoles().size() + "§8/§a" +
                            gameEngine.getModuleHandler().getCurrentModule().getRoles().size(),
                    " §a▪ §fComposition: §a" + (gameConfiguration.isHiddenComposition() ? "§cCachée" : "§aVisible"),
                    "",
                    "§6§l» §eClic-gauche: §fCharger"
            ));
            if (canEdit) {
                lore.add("§6§l» §eClic-droit: §fMettre à jour");
                lore.add("§6§l» §eTouche-drop: §cSupprimer");
            }

            return new ItemBuilder(configuration.getIcon() == Material.AIR ? Heads.CHEST_MINECART.createItemStack(player) :
                    new ItemStack(configuration.getIcon())).setName("§e§l" + configuration.getName()).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            boolean canEdit = configuration.getAuthorId().equals(player.getUniqueId()) ||
                    profile.getRanks().hasPermission(RankWeight.RESP);

            if (clickType == ClickType.DROP) {
                if (!canEdit) {
                    player.sendMessage(CC.prefix("§cTu ne peux pas supprimer cette configuration.", CC.UHC_PREFIX));
                    return;
                }

                BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("Supprimer " + configuration.getId() + " ?", getItem(player), ShowConfigurationsMenu.this, (action) -> {
                    gameEngine.getConfigurationHandler().deleteConfiguration(configuration);
                    action.sendMessage(CC.prefix("§fConfiguration §csupprimée§f avec §asuccès§f.", CC.UHC_PREFIX));
                }));

            } else if (clickType.isLeftClick()) {
                GameHandler gameHandler = gameEngine.getGameHandler();
                if (gameHandler.getGameState() != GameState.WAITING) {
                    player.sendMessage(CC.prefix("§cTu ne peux pas charger une configuration en jeu.", CC.UHC_PREFIX));
                    return;
                }

                if (gameHandler.getStartHandler().isStarting()) {
                    player.sendMessage(CC.prefix("§cTu ne peux pas charger une une configuration en cours de lancement.", CC.UHC_PREFIX));
                    return;
                }

                gameEngine.getConfigurationHandler().loadConfiguration(configuration);
                gameEngine.getGameSidebarHandler().updateTitle();
                player.sendMessage(CC.prefix("§fConfiguration chargée avec §asuccès§f.", CC.UHC_PREFIX));
            } else if (clickType.isRightClick()) {
                if (!canEdit) {
                    player.sendMessage(CC.prefix("§cVous n'avez pas la permission de modifier cette configuration.", CC.UHC_PREFIX));
                    return;
                }

                BukkitAPI.getMenuHandler().openMenu(player, new EditConfigurationMenu(gameEngine, configuration, ShowConfigurationsMenu.this));
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class MyConfigurationsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.STORAGE_MINECART).setLore(
                    "§7Permet d'afficher la liste de vos",
                    "§7configurations sauvegardées",
                    "§7et de les charger ou les modifier.",
                    " ",
                    CC.CLICK_ME
            ).setName("§6§lMes Configurations" + (configurationFilter == ConfigurationFilter.MINE ? " §a§l✔" : "")).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            configurationFilter = ConfigurationFilter.MINE;
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class PublicConfigurationsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.EXPLOSIVE_MINECART).setLore(
                    "§7Permet d'afficher la liste des",
                    "§7configurations publics",
                    "§7et de les charger.",
                    " ",
                    CC.CLICK_ME
            ).setName("§c§lConfigurations Publics" + (configurationFilter == ConfigurationFilter.PUBLIC ? " §a§l✔" : "")).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            configurationFilter = ConfigurationFilter.PUBLIC;
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
