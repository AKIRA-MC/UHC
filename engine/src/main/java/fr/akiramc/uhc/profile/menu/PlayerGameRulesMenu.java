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
        return 5;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        GameHandler gameHandler = gameEngine.getGameHandler();
        GameConfiguration configuration = gameHandler.getGameConfiguration();
        ConfigurationRules rules = configuration.getRules();

        buttons.put(10, new DisplayButton(new ItemBuilder(Material.ITEM_FRAME).setName("§e§lRègles").setLore(
                " §8» §fEnd : §e" + format(false),
                " §8» §fNether : §e" + format(false),
                " ",
                " §8» §fDiamond Limit : §e" + configuration.getLimits().getDiamondLimit(),
                " §8» §fAbsorption : §e" + (true),
                " §8» §fCycle Jour/Nuit : §e" + TimeUtil.getReallyNiceTime2(configuration.getTimers().getCycleTimer() * 1000L),
                " ",
                " §8» §fBordure Initiale : §e±" + configuration.getBorder().getInitialBorder(),
                " §8» §fBordure Finale : §e±" + configuration.getBorder().getFinalBorder(),
                " §8» §fVitesse : §e" + configuration.getBorder().getBorderBlockPerSecond() + " b/s"
        ).toItemStack()));

        buttons.put(11, new DisplayButton(new ItemBuilder(Material.WATCH).setName("§e§lTimers").setLore(
                " §8» §fPvP : §e" + TimeUtil.getReallyNiceTime2(configuration.getTimers().getPvPTimer() * 1000L),
                " §8» §fBordure : §e" + TimeUtil.getReallyNiceTime2(configuration.getTimers().getBorderTimer() * 1000L),
                " §8» §fInvulnérabilité : §e00:30"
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
                " §8» §fSlots : §e" + configuration.getSlots(),
                " §8» §fWhitelist : §e" + format(configuration.isWhitelist()),
                " §8» §fSpectateurs : §e" + format(configuration.isSpectator()),
                " §8» §fNom du Serveur : §e" + (configuration.getName()),
                " §8» §fHost : §e" + host,
                " §8» §fMode de Jeu : §e" + gameEngine.getModuleHandler().getCurrentModule().getName()
        ).toItemStack()));

        buttons.put(15, new DisplayButton(new ItemBuilder(Material.DIAMOND_SWORD).setName("§e§lRègles").setLore(
                " §8» §fCasque en Diamant : §e" + format(rules.isDiamondHelmet()),
                " §8» §fPlastron en Diamant : §e" + format(rules.isDiamondChestplate()),
                " §8» §fPantalon en Diamant : §e" + format(rules.isDiamondLeggings()),
                " §8» §fBottes en Diamant : §e" + format(rules.isDiamondBoots()),
                " §8» §fKnockback : §e" + format(rules.isKnockback()),
                " ",
                " §8» §fPunch : §e" + format(rules.isPunch()),
                " §8» §fRod : §e" + format(rules.isFishingRod()),
                " §8» §fLave : §e" + format(rules.isLavaBucket()),
                " §8» §fDig Down : §e" + format(rules.isDigDown()),
                " §8» §fTower : §e" + format(rules.isTowers()),
                " ",
                " §8» §fEnder Pearl : §e" + format(rules.isEnderPearl()),
                " §8» §fHorse : §e" + format(rules.isHorses()),
                " §8» §fBriquets : §e" + format(rules.isFlintAndSteel())
        ).toItemStack()));

        List<String> scenarios = new ArrayList<>();
        for (Scenario scenario : gameEngine.getGameHandler().getScenarioHandler().getEnabledScenarios()) {
            scenarios.add(" §8» §f" + scenario.getName());
        }
        if (scenarios.isEmpty()) {
            scenarios.add(" §8» §cAucun scénario");
        }

        scenarios.add(" ");
        scenarios.add("§6§l» §eCliquez-ici pour y accéder");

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
                " §8» §fApple Rate : §e" + configuration.getRates().getAppleRate() + "%",
                " §8» §fFlint Rate : §e" + configuration.getRates().getFlintRate() + "%",
                " §8» §fPearl Rate : §e" + configuration.getRates().getEnderPearlRate() + "%",
                " §8» §fXP Rate : §e" + configuration.getRates().getExperienceRate() + "%"
        ).toItemStack()));

        buttons.put(29, new DisplayButton(new ItemBuilder(Material.POTION).setName("§e§lPotions").setLore(
                " §8» §fPotions : §e" + format(configuration.getRules().isPotions())
        ).toItemStack()));

        buttons.put(33, new DisplayButton(new ItemBuilder(Material.ENCHANTED_BOOK).setName("§e§lEnchantements").setLore(
                " §8» §fProtection Fer : §e" + configuration.getEnchantments().getIronProtectionLimit() + " Maximum",
                " §8» §fProtection Diamant : §e" + configuration.getEnchantments().getDiamondProtectionLimit() + " Maximum",
                " ",
                " §8» §fSharpness Fer : §e" + configuration.getEnchantments().getIronSharpnessLimit() + " Maximum",
                " §8» §fSharpness Diamant : §e" + configuration.getEnchantments().getDiamondSharpnessLimit() + " Maximum",
                " ",
                " §8» §fPower : §e" + configuration.getEnchantments().getPowerLimit() + " Maximum",
                " §8» §fFire Aspect : §e" + format(false),
                " §8» §fFlame : §e" + format(false)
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
