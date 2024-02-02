package fr.akiramc.uhc.game.configuration.menu.configuration;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.EngineSavedConfiguration;
import fr.akiramc.uhc.configuration.SavedConfiguration;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.configuration.EngineGameConfiguration;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@AllArgsConstructor
public class SavedConfigurationMenu extends PaginatedMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;
    private SavedFilter savedFilter;

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Configurations";
    }

    @Override
    public int getGlassColor() {
        return 5;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new FilterButton());
        buttons.put(18, new SaveConfigurationButton());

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

        List<SavedConfiguration> savedConfigurations = new ArrayList<>();
        for (SavedConfiguration savedConfiguration : gameEngine.getConfigurationHandler().getSavedConfigurations()) {
            if (!savedFilter.getPredicate().test(savedConfiguration, player)) {
                continue;
            }

            if (!savedConfiguration.getModule().equals(gameEngine.getModuleHandler().getCurrentModule().getName())) {
                continue;
            }

            savedConfiguration.isPublicConfiguration();
            savedConfigurations.add(savedConfiguration);
        }

        savedConfigurations.stream().sorted(Comparator.comparingLong(SavedConfiguration::getCreatedAt).reversed()).forEach(savedConfiguration ->
                buttons.put(buttons.size(), new SavedConfigurationButton(savedConfiguration, this)));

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
    private class SavedConfigurationButton extends Button {
        private final SavedConfiguration savedConfiguration;
        private final Menu oldMenu;

        @Override
        public ItemStack getItem(Player player) {
            GameConfiguration gameConfiguration = savedConfiguration.getGameConfiguration();
            boolean canEdit = savedConfiguration.getAuthorId().equals(player.getUniqueId());

            List<String> lore = new ArrayList<>(Arrays.asList(
                    "",
                    "§8┃ §7Informations :",
                    " §8» §7Auteur : §e" + ClientAPI.getInstance().getProfileHandler().getUsername(savedConfiguration.getAuthorId()),
                    " §8» §7Création : §e" + TimeUtil.formatDate(savedConfiguration.getCreatedAt()),
                    " §8» §7Dernière modification : §e" + TimeUtil.formatDate(savedConfiguration.getLastUpdate()),
                    " §8» §7Publique : §e" + (savedConfiguration.isPublicConfiguration() ? "Oui" : "Non"),
                    "",
                    "§8┃ §7Configuration :",
                    " §8» §7Slots : §e" + gameConfiguration.getSlots(),
                    " §8» §7Bordure : §e" + TimeUtil.niceTimeOM(gameConfiguration.getTimers().getBorderTimer()) +
                            " §8(§f±" + gameConfiguration.getBorder().getInitialBorder() + " §8)",
                    " §8» §7PvP : §e" + TimeUtil.niceTimeOM(gameConfiguration.getTimers().getPvPTimer()),
                    " §8» §7Cycle : §e" + TimeUtil.niceTimeOM(gameConfiguration.getTimers().getCycleTimer()),
                    " ",
                    "§8┃ §7Mode de jeu :",
                    " §8» §7Annonce des rôles : §a" + TimeUtil.niceTimeOM(gameConfiguration.getTimers().getRolesTimer()),
                    " §8» §7Rôles activés : §a" + gameConfiguration.getEnabledRoles().size() + "§8/§a" +
                            gameEngine.getModuleHandler().getCurrentModule().getRoles().size(),
                    " §8» §7Composition : §a" + (gameConfiguration.isHiddenComposition() ? "§cCachée" : "§aVisible"),
                    "",
                    "§6§l» §eClic-gauche : §fCharger"
            ));
            if (canEdit) {
                lore.add("§6§l» §eClic-droit : §fMettre à jour");
                lore.add("§6§l» §eTouche-drop : §cSupprimer");
            }

            return new ItemBuilder(savedConfiguration.getIcon() == Material.AIR ? Heads.CHEST_MINECART.toItemStack() :
                    new ItemStack(savedConfiguration.getIcon())).setName("§e§l" + savedConfiguration.getName()).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            boolean canEdit = savedConfiguration.getAuthorId().equals(player.getUniqueId());

            if (clickType == ClickType.DROP) {
                if (!canEdit) {
                    player.sendMessage(CC.error("Vous ne pouvez pas supprimer cette configuration."));
                    return;
                }

                gameEngine.getConfigurationHandler().deleteConfiguration(savedConfiguration);

            } else if (clickType.isLeftClick()) {
                gameEngine.getConfigurationHandler().loadConfiguration(savedConfiguration);
                player.sendMessage(CC.prefix("§fConfiguration chargée avec §asuccès§f."));
            } else if (clickType.isRightClick()) {
                if (!canEdit) {
                    player.sendMessage(CC.error("Vous ne pouvez pas modifier cette configuration."));
                    return;
                }

                BukkitAPI.getMenuHandler().openMenu(player, new SavedModifyConfigurationMenu(gameEngine, savedConfiguration, oldMenu));
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class SaveConfigurationButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Heads.LIME_PLUS.toItemStack()).setName("§e§lSauvegarder").setLore(Arrays.asList(
                    "§fPermet de §asauvegarder §fla configuration",
                    "§fde la partie.",
                    "",
                    "§6§l» §eCliquez-ici pour sauvegarder"
            )).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            int playerConfigs = (int) gameEngine.getConfigurationHandler().getSavedConfigurations().stream()
                    .filter(savedConfiguration -> savedConfiguration.getAuthorId().equals(player.getUniqueId()))
                    .filter(savedConfiguration -> !savedConfiguration.isPublicConfiguration())
                    .count();
            if (playerConfigs >= 5) {
                player.sendMessage(CC.error("Vous avez atteint la limite de cinq configurations."));
                return;
            }

            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
            if (!gameProfile.isMainHost()) {
                player.sendMessage(CC.error("Vous n'avez pas la permission de sauvegarder la configuration."));
                return;
            }

            UUID host = gameEngine.getGameHandler().getHost();
            if (host == null) {
                player.sendMessage(CC.error("Aucun hôte n'est défini pour la partie."));
                return;
            }

            EngineGameConfiguration clonedConfiguration = gameEngine.getGameHandler().getGameConfiguration().clone();
            EngineSavedConfiguration savedConfiguration = new EngineSavedConfiguration(gameEngine, host, clonedConfiguration);
            gameEngine.getConfigurationHandler().saveConfiguration(savedConfiguration);
            player.sendMessage(CC.prefix("§fConfiguration sauvegardée avec §asuccès§f."));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class FilterButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>(Arrays.asList(
                    "§fPermet de §achanger §fle filtrage du",
                    "§fmenu §edes configurations§f.",
                    " "
            ));

            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            for (SavedFilter value : SavedFilter.values()) {
                boolean hasPower = profile.getRanks().hasPermission(value.getWeight());

                lore.add(" §8» " + (!hasPower ? "§c§m" : ((savedFilter == value ? "§a" : "§7"))) + value.getName());
            }
            lore.add(" ");
            lore.add("§6§l» §eCliquez-ici pour changer");

            return new ItemBuilder(Heads.VALIDATE.toItemStack()).setName("§a§lFiltrage").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            SavedFilter nextFilter = savedFilter.next();

            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!profile.getRanks().hasPermission(nextFilter.getWeight())) {
                nextFilter = nextFilter.next();
            }

            savedFilter = nextFilter;
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
