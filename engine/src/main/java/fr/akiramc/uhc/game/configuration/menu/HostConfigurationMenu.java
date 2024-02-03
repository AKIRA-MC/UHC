package fr.akiramc.uhc.game.configuration.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.AnvilButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.menu.configuration.SavedConfigurationMenu;
import fr.akiramc.uhc.game.configuration.menu.configuration.SavedFilter;
import fr.akiramc.uhc.game.configuration.menu.inventory.StartInventoryMenu;
import fr.akiramc.uhc.game.group.EngineGroupHandler;
import fr.akiramc.uhc.game.scenario.menu.EditScenariosMenu;
import fr.akiramc.uhc.game.start.task.StartTask;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.module.menu.ModuleMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@RequiredArgsConstructor
public class HostConfigurationMenu extends GlassMenu {
    private final GameEngine gameEngine;

    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(13, new ChangeSlotsButton(gameEngine, this));
        buttons.put(22, new GameRulesButton());

        buttons.put(10, new SpectatorButton());

        buttons.put(16, new WorldManagementButton());
        buttons.put(26, new InventoriesButton());

        buttons.put(30, new ScenarioButton());
        buttons.put(32, new ModuleButton());

        buttons.put(18, new ChangeServerNameButton());
        buttons.put(47, new SavedConfigurationButton());

        buttons.put(43, new AnnounceHostButton());
        buttons.put(51, new PartyAccessibilityButton());

        // TODO : Switch the slot of the button
        buttons.put(37, new AutomaticGroupButton());

        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            buttons.put(49, new StartButton());
        }

        return buttons;
    }

    @Override
    public String getTitle(Player paramPlayer) {
        return "Configuration";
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
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(3).setName("§e§lSlots").setLore(
                    "§fPermet de changer le §anombre§f de slots",
                    "§fde la §epartie§f.", "",
                    " §8» §fNombre de slots : §a" + gameEngine.getGameHandler().getGameConfiguration().getSlots(),
                    "",
                    CC.CLICK_ME
            ).setAmount(gameEngine.getGameHandler().getGameConfiguration().getSlots()).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (menu != null) {
                BukkitAPI.getMenuHandler().openMenu(player, new ChangeSlotsMenu(gameEngine, menu));
            }
        }
    }

    private class TeamsButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BANNER).setBannerColor(DyeColor.RED).setName("§e§lTeams").setLore(
                    "§fPermet de §aconfigurer §ftoutes les",
                    "§finformations concernant les §eteams§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            player.sendMessage(CC.error("Cette fonctionnalité n'est pas disponible pour le moment."));
            Button.playFail(player);
        }
    }

    private class SpectatorButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.FIREWORK_CHARGE).setName("§e§lSpectateurs").setLore(
                    "§fPermet d'§aactiver §fou §cdésactiver §fles",
                    "§fspectateurs.",
                    "",
                    " §8» §fSpectateurs: " + (gameEngine.getGameHandler().getGameConfiguration().isSpectator() ? "§aActivés" : "§cDésactivés"),
                    "",
                    CC.CLICK_ME
            ).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            gameEngine.getGameHandler().getGameConfiguration().setSpectator(!gameEngine.getGameHandler().getGameConfiguration().isSpectator());
        }
    }

    private class StartButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            if (gameEngine.getGameHandler().getStartTask() == null)
                return new ItemBuilder(Material.EMERALD_BLOCK).setName("§a§lLancer").setLore(
                        "§fPermet de §alancer §fla partie. Vous pouvez",
                        "§cannuler §fle lancement.",
                        "",
                        CC.CLICK_ME
                ).toItemStack();
            else
                return new ItemBuilder(Material.REDSTONE_BLOCK).setName("§c§lAnnuler").setLore(
                        "§fPermet d'§canuler §fle lancement de la",
                        "§fpartie.",
                        "",
                        CC.CLICK_ME
                ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            EngineGameHandler gameHandler = gameEngine.getGameHandler();

            if (gameHandler.getStartTask() == null) {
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
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.MINECART).setName("§e§lAccès à la partie").setLore(
                    "§fPermet de §aconfigurer §fl'accès à la partie.",
                    "",
                    " §8» §fAccès: " + (gameEngine.getGameHandler().getGameConfiguration().isWhitelist() ? "§cPrivé" : "§aPublic"),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            gameEngine.getGameHandler().getGameConfiguration().setWhitelist(!gameEngine.getGameHandler().getGameConfiguration().isWhitelist());
        }
    }

    private class AnnounceHostButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            EngineGameHandler engineGameHandler = gameEngine.getGameHandler();

            List<String> lore = new ArrayList<>(Arrays.asList(
                    "§fPermet d'annoncer votre partie sur",
                    "§ftous les §alobbies§f.",
                    " "
            ));
            if (engineGameHandler.getAnnounceCooldown() > 0) {
                lore.add(" §8» §fDélai : §c" + TimeUtil.niceTime(engineGameHandler.getAnnounceCooldown()));
                lore.add(" ");
            }
            lore.add("§6§l» §eCliquez-ici pour annoncer");
            return new ItemBuilder(Material.SLIME_BALL).setName("§6§lAnnoncer ma partie").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (gameEngine.getGameHandler().getAnnounceCooldown() > 0) {
                player.sendMessage(CC.error("§cVous devez attendre encore §4" +
                        TimeUtil.niceTime(gameEngine.getGameHandler().getAnnounceCooldown()) +
                        " §cpour pouvoir annoncer votre partie."));
                Button.playFail(player);
                return;
            }

            player.sendMessage(CC.prefix("§fVotre partie a été annoncée sur tous les §alobbies§f."));
            gameEngine.getGameHandler().announceHost();
        }
    }

    private class AutomaticGroupButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            EngineGameHandler engineGameHandler = gameEngine.getGameHandler();
            EngineGroupHandler engineGroupHandler = engineGameHandler.getGroupHandler();

            List<String> lore = new ArrayList<>(Arrays.asList(
                    "§fPermet d'§aactiver §fou §cdésactiver §fles",
                    "§fgroupes automatiques.",
                    "",
                    " §8» §fAutomatique: " + (!engineGroupHandler.isAutomaticGroup() ? "§cDésactivée" : "§aActivée"),
                    ""
            ));

            if (engineGroupHandler.getGroupParameters().isEmpty()) {
                lore.add("§4§l» §c§mCliquez-ici pour y accéder");
            } else {
                lore.add(CC.CLICK_ME);
            }

            return new ItemBuilder(Material.LEASH).setName("§6§lAutomatisation des Groupes").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            EngineGameHandler engineGameHandler = gameEngine.getGameHandler();
            EngineGroupHandler engineGroupHandler = engineGameHandler.getGroupHandler();

            if (engineGroupHandler.getGroupParameters().isEmpty()) {
                return;
            }

            engineGroupHandler.setAutomaticGroup(!engineGroupHandler.isAutomaticGroup());
        }
    }

    private class WorldManagementButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.NETHER_STAR).setName("§e§lGestion du monde").setLore(
                    "§fPermet de §aconfigurer §ftoutes les",
                    "§finformations concernant le §emonde§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new WorldManagementMenu(gameEngine, HostConfigurationMenu.this));
        }
    }

    private class ChangeServerNameButton extends AnvilButton {
        public ChangeServerNameButton() {
            super(new ItemBuilder(Material.NAME_TAG).setName("§e§lNom du serveur").setLore(
                    "§fPermet de changer le §anom §fdu serveur.",
                    "",
                    " §8» §fNom actuel : §a" + gameEngine.getGameHandler().getGameConfiguration().getName(),
                    "",
                    CC.CLICK_ME
            ).toItemStack(), "Renommer la partie", gameEngine.getGameHandler().getGameConfiguration().getName(), (player, s) -> {
                gameEngine.getGameHandler().getGameConfiguration().setName(s);
                player.sendMessage(CC.prefix("§fVous avez changé le nom de la partie en §e" + s + "§f."));
                Button.playSuccess(player);
                BukkitAPI.getMenuHandler().openMenu(player, HostConfigurationMenu.this);
            });
        }
    }

    private class ModuleButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.PRISMARINE_SHARD).setName("§e§lMode de jeu").setLore(
                    "§fPermet de §aconfigurer §fle mode de jeu",
                    "§fde la §epartie§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ModuleMenu(gameEngine, HostConfigurationMenu.this));
        }
    }

    private class GameRulesButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.ITEM_FRAME).setName("§e§lRègles de la partie").setLore(
                    "§fPermet de §aconfigurer §fles règles",
                    "§fde la §epartie§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new GameRulesMenu(gameEngine, HostConfigurationMenu.this));
        }
    }

    private class InventoriesButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.CHEST).setName("§e§lInventaire").setLore(
                    "§fPermet de §aconfigurer §fles inventaires",
                    "§fde la §epartie§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new StartInventoryMenu(gameEngine, HostConfigurationMenu.this));
        }
    }

    private class SavedConfigurationButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.COMPASS).setName("§e§lConfiguration sauvegardée").setLore(
                    "§fPermet de §avoir §ftoutes les",
                    "§fconfigurations §asauvegardées§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new SavedConfigurationMenu(gameEngine, HostConfigurationMenu.this, SavedFilter.MINE));
        }
    }

    private class ScenarioButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BOOK).setName("§e§lScénarios").setLore(
                    "§fPermet d'§aactiver §fou §cdésactiver §fles",
                    "§fscénarios.",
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
