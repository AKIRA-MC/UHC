package fr.akiramc.uhc.profile.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.configuration.list.ConfigurationRules;
import fr.akiramc.uhc.game.configuration.menu.inventory.StartInventoryMenu;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.game.scenario.menu.ViewScenariosMenu;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class PlayerGameRulesMenu extends GlassMenu {
    private final GameEngine gameEngine;

    @Override
    public String getTitle(Player player) {
        return "Configuration de la partie";
    }

    @Override
    public int getGlassColor() {
        return 15;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        GameHandler gameHandler = gameEngine.getGameHandler();
        GameConfiguration configuration = gameHandler.getGameConfiguration();
        ConfigurationRules rules = configuration.getRules();

        buttons.put(10, new DisplayButton(new ItemBuilder(Material.ITEM_FRAME).setName("§e§lRègles").setLore(
                " §8» §7End: §e" + format(false),
                " §8» §7Nether: §e" + format(false),
                " ",
                " §8» §7Diamond Limit: §e" + configuration.getLimits().getDiamondLimit(),
                " §8» §7Absorption: §e" + (true),
                " §8» §7Cycle Jour/Nuit: §e" + TimeUtil.getReallyNiceTime2(configuration.getTimers().getCycleTimer() * 1000L),
                " ",
                " §8» §7Bordure Initiale: §e±" + configuration.getBorder().getInitialBorder(),
                " §8» §7Bordure Finale: §e±" + configuration.getBorder().getFinalBorder(),
                " §8» §7Vitesse: §e" + configuration.getBorder().getBorderBlockPerSecond() + " b/s"
        ).toItemStack()));

        buttons.put(11, new DisplayButton(new ItemBuilder(Material.WATCH).setName("§e§lTimers").setLore(
                " §8» §7PvP: §e" + TimeUtil.getReallyNiceTime2(configuration.getTimers().getPvPTimer() * 1000L),
                " §8» §7Bordure: §e" + TimeUtil.getReallyNiceTime2(configuration.getTimers().getBorderTimer() * 1000L),
                " §8» §7Invulnérabilité: §e00:30"
        ).toItemStack()));

        String host;
        if (gameHandler.getHost() == null) {
            host = "§cAucun";
        } else {
            GameProfile hostProfile = gameEngine.getProfileHandler().getProfile(gameHandler.getHost());
            if (hostProfile == null) {
                host = "§cAucun";
            } else {
                host = hostProfile.getName();
            }
        }
        buttons.put(22, new DisplayButton(new ItemBuilder(Material.INK_SACK).setDurability(6).setName("§e§lGame").setLore(
                " §8» §7Slots: §e" + configuration.getSlots(),
                " §8» §7Whitelist: §e" + format(configuration.isWhitelist()),
                " §8» §7Spectateurs: §e" + format(configuration.isSpectator()),
                " §8» §7Nom du Serveur: §e" + (configuration.getName()),
                " §8» §7Host: §e" + host,
                " §8» §7Mode de Jeu: §e" + gameEngine.getModuleHandler().getCurrentModule().getName()
        ).toItemStack()));

        buttons.put(15, new DisplayButton(new ItemBuilder(Material.DIAMOND_SWORD).setName("§e§lRègles").setLore(
                " §8» §7Casque en Diamant: §e" + format(rules.isDiamondHelmet()),
                " §8» §7Plastron en Diamant: §e" + format(rules.isDiamondChestplate()),
                " §8» §7Pantalon en Diamant: §e" + format(rules.isDiamondLeggings()),
                " §8» §7Bottes en Diamant: §e" + format(rules.isDiamondBoots()),
                " §8» §7Knockback: §e" + format(rules.isKnockback()),
                " ",
                " §8» §7Punch: §e" + format(rules.isPunch()),
                " §8» §7Rod: §e" + format(rules.isFishingRod()),
                " §8» §7Lave: §e" + format(rules.isLavaBucket()),
                " §8» §7Dig Down: §e" + format(rules.isDigDown()),
                " §8» §7Tower: §e" + format(rules.isTowers()),
                " ",
                " §8» §7Ender Pearl: §e" + format(rules.isEnderPearl()),
                " §8» §7Horse: §e" + format(rules.isHorses()),
                " §8» §7Briquets: §e" + format(rules.isFlintAndSteel())
        ).toItemStack()));

        List<String> scenarios = new ArrayList<>();
        for (Scenario scenario : gameEngine.getGameHandler().getScenarioHandler().getEnabledScenarios()) {
            scenarios.add(" §8» §7" + scenario.getName());
        }
        if (scenarios.isEmpty()) {
            scenarios.add(" §8» §cAucun scénario");
        }

        scenarios.add(" ");
        scenarios.add("§f§l» §eCliquez-ici pour y accéder");

        buttons.put(16, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return new ItemBuilder(Material.NETHER_STAR).setName("§e§lScénarios").setLore(scenarios).toItemStack();
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
                if (gameEngine.getGameHandler().getScenarioHandler().getEnabledScenarios().isEmpty()) {
                    player.sendMessage(CC.error("Il semblerait qu'aucun scénario ne soit activé."));
                    return;
                }
                BukkitAPI.getMenuHandler().openMenu(player, new ViewScenariosMenu(gameEngine, PlayerGameRulesMenu.this));
            }
        });

        buttons.put(28, new DisplayButton(new ItemBuilder(Material.APPLE).setName("§e§lDrop Rates").setLore(
                " §8» §7Apple Rate: §e" + configuration.getRates().getAppleRate() + "%",
                " §8» §7Flint Rate: §e" + configuration.getRates().getFlintRate() + "%",
                " §8» §7Pearl Rate: §e" + configuration.getRates().getEnderPearlRate() + "%",
                " §8» §7XP Rate: §e" + configuration.getRates().getExperienceRate() + "%"
        ).toItemStack()));

        buttons.put(29, new DisplayButton(new ItemBuilder(Material.POTION).setName("§e§lPotions").setLore(
                " §8» §7Potions: §e" + format(configuration.getRules().isPotions())
        ).toItemStack()));

        buttons.put(33, new DisplayButton(new ItemBuilder(Material.ENCHANTED_BOOK).setName("§e§lEnchantements").setLore(
                " §8» §7Protection Fer: §e" + configuration.getEnchantments().getIronProtectionLimit() + " Maximum",
                " §8» §7Protection Diamant: §e" + configuration.getEnchantments().getDiamondProtectionLimit() + " Maximum",
                " ",
                " §8» §7Sharpness Fer: §e" + configuration.getEnchantments().getIronSharpnessLimit() + " Maximum",
                " §8» §7Sharpness Diamant: §e" + configuration.getEnchantments().getDiamondSharpnessLimit() + " Maximum",
                " ",
                " §8» §7Power: §e" + configuration.getEnchantments().getPowerLimit() + " Maximum",
                " §8» §7Fire Aspect: §e" + format(false),
                " §8» §7Flame: §e" + format(false)
        ).toItemStack()));

        buttons.put(34, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return new ItemBuilder(Material.CHEST).setName("§e§lInventaire").setLore(
                        "§fPermet de §aregarder §fles inventaires",
                        "§fde la §epartie§f.",
                        " ",
                        CC.CLICK_ME
                ).toItemStack();
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
                BukkitAPI.getMenuHandler().openMenu(player, new StartInventoryMenu(gameEngine, PlayerGameRulesMenu.this));
            }
        });

        buttons.put(42, new DisplayButton(new ItemStack(Material.AIR)));

        return buttons;
    }

    private String format(boolean b) {
        return (b ? "§aActivé" : "§cDésactivé");
    }
}
