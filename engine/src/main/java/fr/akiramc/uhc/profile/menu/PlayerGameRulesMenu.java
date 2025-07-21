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
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        GameHandler gameHandler = gameEngine.getGameHandler();
        GameConfiguration configuration = gameHandler.getGameConfiguration();
        ConfigurationRules rules = configuration.getRules();

        buttons.put(10, new DisplayButton(new ItemBuilder(Material.ITEM_FRAME).setName("§6§lRègles").setLore(
                " §e▪ §fEnd: §e" + format(false),
                " §e▪ §fNether: §e" + format(false),
                " ",
                " §e▪ §fDiamond Limit: §e" + configuration.getLimits().getDiamondLimit(),
                " §e▪ §fAbsorption: §e" + (true),
                " §e▪ §fCycle Jour/Nuit: §e" + TimeUtil.getReallyNiceTime2(configuration.getTimers().getCycleTimer() * 1000L),
                " ",
                " §8▪ §fBordure Initiale: §e±" + configuration.getBorder().getInitialBorder(),
                " §8▪ §fBordure Finale: §e±" + configuration.getBorder().getFinalBorder(),
                " §e▪ §fVitesse: §e" + configuration.getBorder().getBorderBlockPerSecond() + " b/s"
        ).toItemStack()));

        buttons.put(11, new DisplayButton(new ItemBuilder(Material.WATCH).setName("§6§lTimers").setLore(
                " §e▪ §fPvP: §e" + TimeUtil.getReallyNiceTime2(configuration.getTimers().getPvPTimer() * 1000L),
                " §e▪ §fBordure: §e" + TimeUtil.getReallyNiceTime2(configuration.getTimers().getBorderTimer() * 1000L),
                " §e▪ §fInvulnérabilité: §e00:30"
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
        buttons.put(22, new DisplayButton(new ItemBuilder(Material.INK_SACK).setDurability(6).setName("§6§lGame").setLore(
                " §e▪ §fSlots: §e" + configuration.getSlots(),
                " §e▪ §fWhitelist: §e" + format(gameHandler.getWhitelistHandler().isWhitelist()),
                " §e▪ §fSpectateurs: §e" + format(configuration.isSpectator()),
                " §e▪ §fNom du Serveur: §e" + (configuration.getName()),
                " §e▪ §fHost: §e" + host,
                " §e▪ §fMode de Jeu: §e" + gameEngine.getModuleHandler().getCurrentModule().getName()
        ).toItemStack()));

        buttons.put(15, new DisplayButton(new ItemBuilder(Material.DIAMOND_SWORD).setName("§6§lRègles").setLore(
                " §e▪ §fCasque en Diamant: §e" + format(rules.isDiamondHelmet()),
                " §e▪ §fPlastron en Diamant: §e" + format(rules.isDiamondChestplate()),
                " §e▪ §fPantalon en Diamant: §e" + format(rules.isDiamondLeggings()),
                " §e▪ §fBottes en Diamant: §e" + format(rules.isDiamondBoots()),
                " §e▪ §fKnockback: §e" + format(rules.isKnockback()),
                " ",
                " §e▪ §fPunch: §e" + format(rules.isPunch()),
                " §e▪ §fRod: §e" + format(rules.isFishingRod()),
                " §e▪ §fLave: §e" + format(rules.isLavaBucket()),
                " §e▪ §fDig Down: §e" + format(rules.isDigDown()),
                " §e▪ §fTower: §e" + format(rules.isTowers()),
                " ",
                " §e▪ §fEnder Pearl: §e" + format(rules.isEnderPearl()),
                " §e▪ §fHorse: §e" + format(rules.isHorses()),
                " §e▪ §fBriquets: §e" + format(rules.isFlintAndSteel())
        ).toItemStack()));

        List<String> scenarios = new ArrayList<>();
        for (Scenario scenario : gameEngine.getGameHandler().getScenarioHandler().getEnabledScenarios()) {
            scenarios.add(" §8▪ §7" + scenario.getName());
        }
        if (scenarios.isEmpty()) {
            scenarios.add(" §4▪ §cAucun scénario");
        }

        scenarios.add(" ");
        scenarios.add("§6§l» §eCliquez-ici pour y accéder");

        buttons.put(16, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return new ItemBuilder(Material.NETHER_STAR).setName("§6§lScénarios").setLore(scenarios).toItemStack();
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
                if (gameEngine.getGameHandler().getScenarioHandler().getEnabledScenarios().isEmpty()) {
                    player.sendMessage(CC.prefix("§cAucun scénario n'est activé.", CC.UHC_PREFIX));
                    return;
                }
                BukkitAPI.getMenuHandler().openMenu(player, new ViewScenariosMenu(gameEngine, PlayerGameRulesMenu.this));
            }
        });

        buttons.put(28, new DisplayButton(new ItemBuilder(Material.APPLE).setName("§6§lDrop Rates").setLore(
                " §e▪ §fApple Rate: §e" + configuration.getRates().getAppleRate() + "%",
                " §e▪ §fFlint Rate: §e" + configuration.getRates().getFlintRate() + "%",
                " §e▪ §fPearl Rate: §e" + configuration.getRates().getEnderPearlRate() + "%",
                " §e▪ §fXP Rate: §e" + configuration.getRates().getExperienceRate() + "%"
        ).toItemStack()));

        buttons.put(29, new DisplayButton(new ItemBuilder(Material.POTION).setName("§6§lPotions").setLore(
                " §e▪ §fPotions: §e" + format(configuration.getRules().isPotions())
        ).toItemStack()));

        buttons.put(33, new DisplayButton(new ItemBuilder(Material.ENCHANTED_BOOK).setName("§6§lEnchantements").setLore(
                " §e▪ §fProtection Fer: §e" + configuration.getEnchantments().getIronProtectionLimit() + " Maximum",
                " §e▪ §fProtection Diamant: §e" + configuration.getEnchantments().getDiamondProtectionLimit() + " Maximum",
                " ",
                " §e▪ §fSharpness Fer: §e" + configuration.getEnchantments().getIronSharpnessLimit() + " Maximum",
                " §e▪ §fSharpness Diamant: §e" + configuration.getEnchantments().getDiamondSharpnessLimit() + " Maximum",
                " ",
                " §e▪ §fPower: §e" + configuration.getEnchantments().getPowerLimit() + " Maximum",
                " §e▪ §fFire Aspect: §e" + format(false),
                " §e▪ §fFlame: §e" + format(false)
        ).toItemStack()));

        buttons.put(34, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return new ItemBuilder(Material.CHEST).setName("§6§lInventaire").setLore(
                        "§7Permet de §aregarder §7les",
                        "§7inventaires de la §bpartie§7.",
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
