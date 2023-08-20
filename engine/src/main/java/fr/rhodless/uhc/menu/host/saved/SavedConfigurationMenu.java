package fr.rhodless.uhc.menu.host.saved;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.rank.Rank;
import fr.rhodless.shared.util.TimeUtil;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.GameHandler;
import fr.rhodless.uhc.game.config.GameConfiguration;
import fr.rhodless.uhc.module.Module;
import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.saves.EngineSavedConfiguration;
import fr.rhodless.uhc.saves.SavedConfiguration;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@RequiredArgsConstructor
public class SavedConfigurationMenu extends PaginatedMenu {
    private final Menu oldMenu;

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

        buttons.put(18, new SaveConfigurationButton());

        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        GameHandler gameHandler = GameAPI.getGameHandler();
        UUID host = gameHandler.getHost();

        if(host == null){
            return buttons;
        }

        List<SavedConfiguration> savedConfigurations = new ArrayList<>();
        Rank rank = ClientAPI.getInstance().getProfileHandler().getProfile(player.getUniqueId()).getRanks().getActiveGrant().getRank();

        for (SavedConfiguration savedConfiguration : GameAPI.getSavedConfigurationHandler().getSavedConfigurations()) {
            if (!savedConfiguration.getModule().equals(GameAPI.getModuleHandler().getCurrentModule().getName())) {
                continue;
            }

            if (savedConfiguration.isPublicConfiguration()) {
                savedConfigurations.add(savedConfiguration);
                continue;
            }

            if (!rank.isAdministrator() && savedConfiguration.getAuthorId().equals(host)) {
                savedConfigurations.add(savedConfiguration);
                continue;
            }

            savedConfigurations.add(savedConfiguration);
        }

        savedConfigurations.stream().sorted(Comparator.comparingLong(SavedConfiguration::getCreatedAt).reversed()).forEach(savedConfiguration -> {
            buttons.put(buttons.size(), new SavedConfigurationButton(savedConfiguration, this));
        });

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
    private static class SavedConfigurationButton extends Button {
        private final SavedConfiguration savedConfiguration;
        private final Menu oldMenu;

        @Override
        public ItemStack getItem(Player p0) {

            GameConfiguration gameConfiguration = savedConfiguration.getGameConfiguration();

            List<String> lore = Arrays.asList(
                    "",
                    "§8Informations :",
                    "§8▎ §fAuteur : §a" + ClientAPI.getInstance().getProfileHandler().getUsername(savedConfiguration.getAuthorId()),
                    "§8▎ §fCréation : §a" + TimeUtil.formatDate(savedConfiguration.getCreatedAt()),
                    "§8▎ §fDernière modification : §a" + TimeUtil.formatDate(savedConfiguration.getLastUpdate()),
                    "§8▎ §fPublique : §a" + (savedConfiguration.isPublicConfiguration() ? "Oui" : "Non"),
                    "",
                    "§8Configuration :",
                    "§8▎ §fSlots : §a" + gameConfiguration.getSlots(),
                    "§8▎ §fBordure : §a" + TimeUtil.niceTimeOM(gameConfiguration.getTimers().getBorderTimer()) + " §8(§f±" + gameConfiguration.getBorder().getInitialBorder() + " §8)",
                    "§8▎ §fPvP : §a" + TimeUtil.niceTimeOM(gameConfiguration.getTimers().getPvPTimer()),
                    "§8▎ §fCycle : §a" + TimeUtil.niceTimeOM(gameConfiguration.getTimers().getCycleTimer()),
                    "",
                    "§8Enchantements :",
                    "§8▎ §fPower : §a" + gameConfiguration.getEnchantments().getPowerLimit(),
                    "§8▎ §fSharpness Fer : §a" + gameConfiguration.getEnchantments().getIronSharpnessLimit(),
                    "§8▎ §fSharpness Diamant : §a" + gameConfiguration.getEnchantments().getDiamondSharpnessLimit(),
                    "§8▎ §fProtection Fer : §a" + gameConfiguration.getEnchantments().getIronProtectionLimit(),
                    "§8▎ §fProtection Diamant : §a" + gameConfiguration.getEnchantments().getDiamondProtectionLimit(),
                    "",
                    "§6§l» §eCliquez-gauche pour charger",
                    "§6§l» §eCliquez-droit pour mettre à jour",
                    "§6§l» §eTouche drop pour supprimer"
            );

            return new ItemBuilder(savedConfiguration.getIcon() == Material.AIR ? Heads.CHEST_MINECART.toItemStack() : new ItemStack(savedConfiguration.getIcon())).setName("§e§l" + savedConfiguration.getName()).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {

            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(player.getUniqueId());
            Rank rank = ClientAPI.getInstance().getProfileHandler().getProfile(player.getUniqueId()).getRanks().getActiveGrant().getRank();

            boolean permission = savedConfiguration.getAuthorId().equals(player.getUniqueId()) && gameProfile.isMainHost() || rank.isAdministrator();

            if (clickType == ClickType.DROP) {

                if(!permission){
                    player.sendMessage(CC.error("§cVous n'avez pas la permission de supprimer cette configuration."));
                    return;
                }

                GameAPI.getSavedConfigurationHandler().deleteConfiguration(savedConfiguration);

            } else if (clickType == ClickType.LEFT) {

                if(!permission){
                    player.sendMessage(CC.error("§cVous n'avez pas la permission de charger cette configuration."));
                    return;
                }

                GameAPI.getSavedConfigurationHandler().loadConfiguration(savedConfiguration);
                player.sendMessage(CC.prefix("§fConfiguration chargée avec §asuccès§f."));

            } else if(clickType == ClickType.RIGHT) {

                if(!permission){
                    player.sendMessage(CC.error("§cVous n'avez pas la permission de modifier cette configuration."));
                    return;
                }

                BukkitAPI.getMenuHandler().openMenu(player, new SavedModifyConfigurationMenu(savedConfiguration, oldMenu));
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private static class SaveConfigurationButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Heads.VALIDATE.toItemStack()).setName("§e§lSauvegarder").setLore(Arrays.asList(
                    "§fPermet de §asauvegarder §fla configuration",
                    "§fde la partie.",
                    "",
                    "§6§l» §eCliquez-ici pour sauvegarder"
            )).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(player.getUniqueId());
            Rank rank = ClientAPI.getInstance().getProfileHandler().getProfile(player.getUniqueId()).getRanks().getActiveGrant().getRank();

            if(!gameProfile.isMainHost() && !rank.isModerator()){
                player.sendMessage(CC.error("§cVous n'avez pas la permission de sauvegarder la configuration."));
                return;
            }

            UUID host = GameAPI.getGameHandler().getHost();

            if(host == null){
                player.sendMessage(CC.error("§cAucun hôte n'est défini pour la partie."));
                return;
            }

            EngineSavedConfiguration savedConfiguration = new EngineSavedConfiguration(host, GameEngine.getInstance().getGameHandler().getGameConfiguration());
            GameAPI.getSavedConfigurationHandler().saveConfiguration(savedConfiguration);
            player.sendMessage(CC.prefix("§fConfiguration sauvegardée avec §asuccès§f."));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
