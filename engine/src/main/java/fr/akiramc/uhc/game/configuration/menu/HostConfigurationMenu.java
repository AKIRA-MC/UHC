package fr.akiramc.uhc.game.configuration.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.AnvilButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.menu.list.SettingsConfigurationMenu;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.scenario.menu.EditScenariosMenu;
import fr.akiramc.uhc.game.start.task.StartTask;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.game.whitelist.WhitelistHandler;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.menu.ModuleMenu;
import fr.akiramc.uhc.game.configuration.menu.team.TeamManageMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class HostConfigurationMenu extends GlassMenu {
    public static final String STEVE_HEAD_SKULL = "ewogICJ0aW1lc3RhbXAiIDogMTcyNDE4MTk4MDAyNSwKICAicHJvZmlsZUlkIiA6ICI3ZDBjYjBkNjE4NzY0Y" +
            "jNiYmIzMzI4Y2RlMjY2NTMwOCIsCiAgInByb2ZpbGVOYW1lIiA6ICJNckZyZWFreXkiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJl" +
            "cyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGYzOGI3NWVlMGExMmUxMTl" +
            "mZjE4YjRkM2QwM2JkMjljODhhYmU1MTEyNzE4NWI4YTlhNjAxZWIwNDg2YmM2NyIKICAgIH0sCiAgICAiQ0FQRSIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly" +
            "90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2Q5ZDgyYWIxN2ZkOTIwMjJkYmQ0YTg2Y2RlNGMzODJhNzU0MGUxMTdmYWU3YjlhMjg1MzY1ODUwNWE4M" +
            "DYyNSIKICAgIH0KICB9Cn0=";

    private final GameEngine gameEngine;

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(13, new ChangeSlotsButton(gameEngine, this));

        buttons.put(24, new ModuleButton());
        buttons.put(22, new GameRulesButton());
        buttons.put(20, new TeamsManagementButton());

        buttons.put(37, new ConfigurationButton());
        buttons.put(38, new ScenarioButton());
        buttons.put(39, new ChangeServerNameButton());

        buttons.put(42, new AnnounceHostButton());
        buttons.put(43, new PartyAccessibilityButton());

        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            buttons.put(49, new StartButton());
        }

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return "Configurer la partie";
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @RequiredArgsConstructor
    public static class ChangeSlotsButton extends Button {
        private final GameEngine gameEngine;

        private final HostConfigurationMenu menu;

        @Override
        public ItemStack getItem(Player player) {
            Module module = gameEngine.getModuleHandler().getCurrentModule();
            List<String> lore = new ArrayList<>(List.of(
                    "§7Permet de changer le nombre",
                    "§7de slots de la partie.",
                    "",
                    " §b▪ §fSlots: §b" + gameEngine.getGameHandler().getGameConfiguration().getSlots(),
                    ""
            ));
            if (module.hasRoles() && !module.isRoleDistributionPerTeam()) {
                lore.add("§4⚠ §cLe nombre de slots est le");
                lore.add("  §cnombre de rôles activées");
                lore.add(" ");
                lore.add("§4§L» §c§mCliquez-ici pour y accéder");
            } else {
                lore.add("§6§L» §eCliquez-ici pour y accéder");
            }

            return new ItemBuilder(Material.SKULL_ITEM).setDurability(3).setTexture(STEVE_HEAD_SKULL).setName("§6§lSlots").setLore(lore)
                    .setAmount(gameEngine.getGameHandler().getGameConfiguration().getSlots()).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            Module module = gameEngine.getModuleHandler().getCurrentModule();
            if (menu != null && (!module.hasRoles() || module.isRoleDistributionPerTeam())) {
                BukkitAPI.getMenuHandler().openMenu(player, new ChangeSlotsMenu(gameEngine, menu));
            }
        }
    }

    private class StartButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            if (gameEngine.getGameHandler().getStartTask() == null)
                return new ItemBuilder(Material.EMERALD_BLOCK).setName("§a§lLancer").setLore(
                        "§7Permet de §alancer§7 la partie.",
                        "§7Vous pouvez §cannuler§7 le lancement",
                        "§7en cliquant à nouveau.",
                        "",
                        CC.CLICK_ME
                ).toItemStack();
            else
                return new ItemBuilder(Material.REDSTONE_BLOCK).setName("§c§lAnnuler").setLore(
                        "§7Permet d'§cannuler§7 le lancement",
                        "§7de la partie.",
                        "",
                        CC.CLICK_ME
                ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            EngineGameHandler gameHandler = gameEngine.getGameHandler();
            Module module = gameEngine.getModuleHandler().getCurrentModule();

            if (gameHandler.getStartTask() == null) {
                if (module != null && module.shouldStart(player)) {
                    return;
                }

                gameHandler.setStartTask(new StartTask(gameEngine));
            } else {
                gameHandler.getStartTask().cancel();
                gameHandler.setStartTask(null);
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class PartyAccessibilityButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            WhitelistHandler whitelistHandler = gameEngine.getGameHandler().getWhitelistHandler();
            return new ItemBuilder(Material.MINECART).setName("§6§lAccès à la Partie").setLore(
                    "§7Permet de §bconfigurer§7 l'accès",
                    "§7à la partie.",
                    "",
                    " §6▪ §fÉtat: " + (whitelistHandler.isWhitelist() ? "§c§lFermé" : "§a§lOuvert"),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (gameEngine.getGameHandler().isPrivateServer()) {
                player.sendMessage(CC.prefix("§cTu ne peux pas ouvrir une partie qui est privée.", CC.UHC_PREFIX));
                Button.playFail(player);
                return;
            }

            WhitelistHandler whitelistHandler = gameEngine.getGameHandler().getWhitelistHandler();
            whitelistHandler.setWhitelist(!whitelistHandler.isWhitelist());
        }
    }

    private class AnnounceHostButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            EngineGameHandler engineGameHandler = gameEngine.getGameHandler();

            List<String> lore = new ArrayList<>(Arrays.asList(
                    "§7Permet d'envoyer une annonce",
                    "§7de votre partie sur tous les",
                    "§7lobbies.",
                    " "
            ));
            if (engineGameHandler.getAnnounceCooldown() > 0) {
                lore.add(" §c▪ §fDélai: §c" + TimeUtil.niceTime(engineGameHandler.getAnnounceCooldown()));
                lore.add(" ");
            }
            lore.add("§6§l» §eCliquez-ici pour annoncer");
            return new ItemBuilder(Material.INK_SACK).setDurability(10).setName("§6§lAnnoncer ma partie").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (gameEngine.getGameHandler().isPrivateServer()) {
                player.sendMessage(CC.prefix("§cTu ne peux pas annoncer une partie qui est privée.", CC.UHC_PREFIX));
                Button.playFail(player);
                return;
            }

            if (gameEngine.getGameHandler().getWhitelistHandler().isWhitelist()) {
                player.sendMessage(CC.prefix("§cTu dois ouvrir ta partie avant de l'annoncer.", CC.UHC_PREFIX));
                Button.playFail(player);
                return;
            }

            if (gameEngine.getGameHandler().getAnnounceCooldown() > 0) {
                Button.playFail(player);
                return;
            }

            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
            player.sendMessage(CC.prefix("§fTa partie a été annoncée sur tous les §alobbies§f.", CC.UHC_PREFIX));
            gameEngine.getGameHandler().announceHost();
            player.closeInventory();
        }
    }

    private class TeamsManagementButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            Module module = gameEngine.getModuleHandler().getCurrentModule();
            return new ItemBuilder(Material.BANNER).setDurability(1).setName("§6§lGestions des Équipes").setLore(
                    "§7Permet de §bconfigurer§7 la",
                    "§7taille des équipes ainsi que",
                    "§7leurs §aparamètres§7.",
                    "",
                    module.hasTeam() ? CC.CLICK_ME : "§4§l» §c§mCliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            Module module = gameEngine.getModuleHandler().getCurrentModule();
            if (!module.hasTeam()) {
                player.sendMessage(CC.prefix("§cLa gestion des équipes est désactivée pour ce mode de jeu.", CC.UHC_PREFIX));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new TeamManageMenu(gameEngine, HostConfigurationMenu.this));
        }
    }

    private class ChangeServerNameButton extends AnvilButton {
        public ChangeServerNameButton() {
            super(new ItemBuilder(Material.NAME_TAG).setName("§6§lNom du serveur").setLore(
                    "§7Permet de changer le nom",
                    "§7du serveur.",
                    "",
                    " §6▪ §fNom actuel: §6" + gameEngine.getGameHandler().getGameConfiguration().getName(),
                    "",
                    CC.CLICK_ME
            ).toItemStack(), "Renommer la partie", gameEngine.getGameHandler().getGameConfiguration().getName(), (player, s) -> {
                if (s == null || s.isBlank() || s.isEmpty()) {
                    s = gameEngine.getModuleHandler().getCurrentModule().getDisplayName();
                }

                gameEngine.getGameHandler().getGameConfiguration().setName(s);
                gameEngine.getGameSidebarHandler().updateTitle();

                player.sendMessage(CC.prefix("§fTu as changé le nom de ta partie en §6" + s + "§f.", CC.UHC_PREFIX));
                Button.playSuccess(player);
                BukkitAPI.getMenuHandler().openMenu(player, HostConfigurationMenu.this);
            });
        }
    }

    private class ModuleButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            Menu currentMenu = gameEngine.getModuleHandler().getCurrentModule().getModuleMenu(player, HostConfigurationMenu.this);
            boolean enabled = gameEngine.getModuleHandler().getCurrentModule().hasRoles() || currentMenu != null;
            return new ItemBuilder(gameEngine.getModuleHandler().getCurrentModule().getItemStack()).setName("§6§lMode de jeu").setLore(
                    "§7Permet de §bconfigurer§7 les",
                    "§7paramètres du §amodule§7 de",
                    "§7la partie.",
                    "",
                    enabled ? CC.CLICK_ME : "§4§l» §c§mCliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            Menu currentMenu = gameEngine.getModuleHandler().getCurrentModule().getModuleMenu(player, HostConfigurationMenu.this);
            if (currentMenu != null) {
                BukkitAPI.getMenuHandler().openMenu(player, currentMenu);
                return;
            }

            if (!gameEngine.getModuleHandler().getCurrentModule().hasRoles()) {
                player.sendMessage(CC.prefix("§cCe mode de jeu ne possède pas de configuration.", CC.UHC_PREFIX));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new ModuleMenu(gameEngine, HostConfigurationMenu.this));
        }
    }

    private class GameRulesButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.REDSTONE_COMPARATOR).setName("§6§lConfiguration").setLore(
                    "§7Permet de §bconfigurer§7 les",
                    "§7paramètres de la §cpartie§f.",
                    "",
                    CC.CLICK_ME
            ).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new GameRulesMenu(gameEngine, HostConfigurationMenu.this));
        }
    }

    private class ConfigurationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.STORAGE_MINECART).setName("§6§lPre-Configurations").setLore(
                    "§7Permet de §bcharger§7 ou de",
                    "§7§asauvegarder§7 les configurations",
                    "§7de la partie.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new SettingsConfigurationMenu(gameEngine, HostConfigurationMenu.this));
        }
    }

    private class ScenarioButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BOOK_AND_QUILL).setName("§6§lScénarios").setLore(
                    "§7Permet de gérer les §ascénarios",
                    "§7de la partie.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new EditScenariosMenu(gameEngine, HostConfigurationMenu.this));
        }
    }
}
