package fr.akiramc.uhc.menu.host;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.AnvilButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.group.EngineGroupHandler;
import fr.akiramc.uhc.game.group.GroupHandler;
import fr.akiramc.uhc.game.start.task.StartTask;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.menu.host.inventory.StartInventoryMenu;
import fr.akiramc.uhc.menu.host.module.ModuleMenu;
import fr.akiramc.uhc.menu.host.saved.SavedConfigurationMenu;
import fr.akiramc.uhc.menu.host.saved.SavedFilter;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class HostConfigurationMenu extends GlassMenu {
    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(13, new ChangeSlotsButton());
        buttons.put(22, new GameRulesButton());

        buttons.put(10, new SpectatorButton());
//        buttons.put(37, new GameDateButton());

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

        if (GameAPI.getGameHandler().getGameState() == GameState.WAITING) {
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

    public static class ChangeSlotsButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(3).setName("§e§lSlots").setLore(
                    "§fPermet de changer le §anombre§f de slots",
                    "§fde la §epartie§f.", "",
                    " §8» §fNombre de slots : §a" + GameAPI.getGameHandler().getGameConfiguration().getSlots(),
                    "",
                    CC.CLICK_ME
            ).setAmount(GameAPI.getGameHandler().getGameConfiguration().getSlots()).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ChangeSlotsMenu(new HostConfigurationMenu()));
        }
    }

    private static class TeamsButton extends Button {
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

    private static class SpectatorButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.FIREWORK_CHARGE).setName("§e§lSpectateurs").setLore(
                    "§fPermet d'§aactiver §fou §cdésactiver §fles",
                    "§fspectateurs.",
                    "",
                    " §8» §fSpectateurs: " + (GameAPI.getGameHandler().getGameConfiguration().isSpectator() ? "§aActivés" : "§cDésactivés"),
                    "",
                    CC.CLICK_ME
            ).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameAPI.getGameHandler().getGameConfiguration().setSpectator(!GameAPI.getGameHandler().getGameConfiguration().isSpectator());
        }
    }

    private static class StartButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            if (GameEngine.getInstance().getGameHandler().getStartExecutorRunnable() == null)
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
            EngineGameHandler gameHandler = GameEngine.getInstance().getGameHandler();

            if (gameHandler.getStartExecutorRunnable() == null) {
                gameHandler.setStartExecutorRunnable(new StartTask());
            } else {
                gameHandler.getStartExecutorRunnable().cancel();
                gameHandler.setStartExecutorRunnable(null);
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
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
            BukkitAPI.getMenuHandler().openMenu(player, new EditScenariosMenu(HostConfigurationMenu.this));
        }
    }

    private static class WorldManagementButton extends Button {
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
            BukkitAPI.getMenuHandler().openMenu(player, new WorldManagementMenu(new HostConfigurationMenu()));
        }
    }

    private static class ChangeServerNameButton extends AnvilButton {
        public ChangeServerNameButton() {
            super(new ItemBuilder(Material.NAME_TAG).setName("§e§lNom du serveur").setLore(
                    "§fPermet de changer le §anom §fdu serveur.",
                    "",
                    " §8» §fNom actuel : §a" + GameAPI.getGameHandler().getGameConfiguration().getName(),
                    "",
                    CC.CLICK_ME
            ).toItemStack(), "Renommer la partie", GameAPI.getGameHandler().getGameConfiguration().getName(), (player, s) -> {
                GameAPI.getGameHandler().getGameConfiguration().setName(s);
                player.sendMessage(CC.prefix("§fVous avez changé le nom de la partie en §e" + s + "§f."));
                Button.playSuccess(player);
                BukkitAPI.getMenuHandler().openMenu(player, new HostConfigurationMenu());
            });
        }
    }

    private static class ModuleButton extends Button {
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
            BukkitAPI.getMenuHandler().openMenu(player, new ModuleMenu(new HostConfigurationMenu()));
        }
    }

    private static class PartyAccessibilityButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.MINECART).setName("§e§lAccès à la partie").setLore(
                    "§fPermet de §aconfigurer §fl'accès à la partie.",
                    "",
                    " §8» §fAccès: " + (GameAPI.getGameHandler().getGameConfiguration().isWhitelist() ? "§cPrivé" : "§aPublic"),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameAPI.getGameHandler().getGameConfiguration().setWhitelist(!GameAPI.getGameHandler().getGameConfiguration().isWhitelist());
        }
    }

    private static class WhitelistPlayersButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BOOK_AND_QUILL).setName("§e§lJoueurs Whitelist").setLore(
                    "§fPermet de §aconfigurer §fles joueurs whitelist",
                    "§fde la §epartie§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new WhitelistPlayersMenu(new HostConfigurationMenu()));
        }
    }

    private static class GameRulesButton extends Button {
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
            BukkitAPI.getMenuHandler().openMenu(player, new GameRulesMenu(new HostConfigurationMenu()));
        }
    }

    // removed from the menu
    private static class CoHostsPlayersButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.COMPASS).setName("§e§lCo-Hosts").setLore(
                    "§fPermet de §aconfigurer §fles joueurs co-hosts",
                    "§fde la §epartie§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new CoHostsPlayersMenu(new HostConfigurationMenu()));
        }
    }

    private static class InventoriesButton extends Button {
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
            BukkitAPI.getMenuHandler().openMenu(player, new StartInventoryMenu(new HostConfigurationMenu()));
        }
    }

    private static class SavedConfigurationButton extends Button {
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
            BukkitAPI.getMenuHandler().openMenu(player, new SavedConfigurationMenu(new HostConfigurationMenu(), SavedFilter.MINE));
        }
    }

    private static class AnnounceHostButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            EngineGameHandler engineGameHandler = GameEngine.getInstance().getGameHandler();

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
            if (GameEngine.getInstance().getGameHandler().getAnnounceCooldown() > 0) {
                player.sendMessage(CC.error("§cVous devez attendre encore §4" + TimeUtil.niceTime(GameEngine.getInstance().getGameHandler().getAnnounceCooldown()) + " §cpour pouvoir annoncer votre partie."));
                Button.playFail(player);
                return;
            }

            player.sendMessage(CC.prefix("§fVotre partie a été annoncée sur tous les §alobbies§f."));
            GameEngine.getInstance().getGameHandler().announceHost();
        }
    }

    private static class AutomaticGroupButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            EngineGameHandler engineGameHandler = GameEngine.getInstance().getGameHandler();
            EngineGroupHandler engineGroupHandler = engineGameHandler.getGroupHandler();

            List<String> lore = new ArrayList<>(Arrays.asList(
                    "§fPermet d'§aactiver §fou §cdésactiver §fles",
                    "§fgroupes automatiques.",
                    "",
                    " §8» §fAutomatique: " + (!engineGroupHandler.isAutomaticGroup() ? "§cDésactivée" : "§aActivée"),
                    ""
            ));

            if(engineGroupHandler.getGroupParameters().isEmpty()) {
                lore.add("§4§l» §c§mCliquez-ici pour y accéder");
            } else {
                lore.add(CC.CLICK_ME);
            }

            return new ItemBuilder(Material.LEASH).setName("§6§lAutomatisation des Groupes").setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            EngineGameHandler engineGameHandler = GameEngine.getInstance().getGameHandler();
            EngineGroupHandler engineGroupHandler = engineGameHandler.getGroupHandler();

            if(engineGroupHandler.getGroupParameters().isEmpty()){
                return;
            }

            engineGroupHandler.setAutomaticGroup(!engineGroupHandler.isAutomaticGroup());
        }
    }
}
