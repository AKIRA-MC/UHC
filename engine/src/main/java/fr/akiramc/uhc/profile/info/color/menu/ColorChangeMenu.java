package fr.akiramc.uhc.profile.info.color.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.reduced.ReducedPaginatedMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.color.WrappedColor;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class ColorChangeMenu extends ReducedPaginatedMenu {
    private final GameEngine gameEngine;
    private final List<GameProfile> profiles;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Couleur " + (profiles.size() == 1 ? profiles.get(0).getName() : "de " + profiles.size() + " joueurs");
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (WrappedColor value : WrappedColor.values()) {
            buttons.put(buttons.size(), new ColorButton(value));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        EngineGameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);

        return Map.of(
                4, new Button() {
                    @Override
                    public ItemStack getItem(Player player) {
                        return new ItemBuilder(Material.REDSTONE_COMPARATOR).setName("§6§lParamètres").setLore(
                                "§7Permet de changer les paramètres",
                                "§7de ce menu.",
                                " ",
                                " §8» " + (playerProfile.isShowWoolsInColor() ? "§7" : "§a") + "Afficher des colorants",
                                " §8» " + (playerProfile.isShowWoolsInColor() ? "§a" : "§7") + "Afficher des laines",
                                " ",
                                "§f§l» §eCliquez-ici pour changer"
                        ).addEnchant(Enchantment.DURABILITY, 1).hideItemFlags().toItemStack();
                    }

                    @Override
                    public void clicked(Player player, ClickType clickType) {
                        playerProfile.setShowWoolsInColor(!playerProfile.isShowWoolsInColor());
                    }

                    @Override
                    public boolean shouldUpdate(Player player, ClickType clickType) {
                        return true;
                    }
                }
        );
    }

    @Override
    public boolean hasHeader() {
        return false;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private class ColorButton extends Button {
        private final WrappedColor color;

        @Override
        public ItemStack getItem(Player player) {
            EngineGameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
            GameProfile singleProfile = profiles.size() == 1 ? profiles.get(0) : null;
            boolean alreadySelected = singleProfile != null && playerProfile.getColor().getColor(singleProfile) == color;

            ItemStack itemStack = new ItemStack(playerProfile.isShowWoolsInColor() ? Material.WOOL : Material.INK_SACK);
            itemStack.setDurability(playerProfile.isShowWoolsInColor() ? color.getDyeColor().getWoolData() : color.getDyeColor().getDyeData());

            ItemBuilder builder = new ItemBuilder(itemStack).setLore(alreadySelected ? "§4§l» §c§mDéjà sélectionné" : "§f§l» §eCliquez-ici pour attribuer")
                    .setName(color.getChatColor() + "§l" + color.getName()).hideItemFlags();
            if (alreadySelected) {
                builder.addEnchant(Enchantment.DURABILITY, 1);
            }
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            GameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
            for (GameProfile profile : profiles) {
                playerProfile.getColor().setColor(profile, color);
            }

            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 1f, 1f);
            if (oldMenu == null) {
                player.closeInventory();
            } else {
                BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
            }
        }
    }
}
