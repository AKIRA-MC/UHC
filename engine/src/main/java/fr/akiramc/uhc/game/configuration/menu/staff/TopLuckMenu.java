package fr.akiramc.uhc.game.configuration.menu.staff;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class TopLuckMenu extends PaginatedMenu {
    private final GameEngine gameEngine;
    private boolean diamond = false;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Top Luck";
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        return Map.of(4, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                List<String> lore = new ArrayList<>();
                lore.add("§7Permet de changer le filtre du");
                lore.add("§btop luck§7");
                lore.add(" ");
                lore.add(" §8▪ " + (diamond ? "§b" : "§7") + "Diamants");
                lore.add(" §8▪ " + (diamond ? "§7" : "§e") + "Ors");
                lore.add(" ");
                lore.add("§6§l» §eCliquez-ici pour changer le filtre");

                return new ItemBuilder(Heads.VALIDATE.createItemStack(player)).setName("§a§lFiltre").setLore(lore).toItemStack();
            }

            @Override
            public void clicked(Player player, ClickType clickType) {
                diamond = !diamond;
            }

            @Override
            public boolean shouldUpdate(Player player, ClickType clickType) {
                return true;
            }
        });
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        gameEngine.getProfileHandler().getProfiles().stream()
                .filter(gameProfile -> gameProfile.getMinedDiamonds() > 0 || gameProfile.getMinedGold() > 0)
                .sorted((o1, o2) -> {
                    int o1Total;
                    int o2Total;
                    if (diamond) {
                        o1Total = o1.getMinedDiamonds();
                        o2Total = o2.getMinedDiamonds();
                    } else {
                        o1Total = o1.getMinedGold();
                        o2Total = o2.getMinedGold();
                    }

                    return Integer.compare(o2Total, o1Total);
                }).forEach(gameProfile -> buttons.put(buttons.size(), new TopLuckButton(gameProfile)));

        return buttons;
    }

    @RequiredArgsConstructor
    private class TopLuckButton extends Button {
        private final GameProfile gameProfile;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(SkullType.PLAYER.ordinal()).setSkullOwner(gameProfile.getName()).setLore(
                    "§7Permet de voir le nombre de",
                    "§bdiamants§7 et d'§eor §7miné par",
                    "§7ce joueur.",
                    " ",
                    " §b▪ §fDiamants minés: §b" + gameProfile.getMinedDiamonds(),
                    " §e▪ §fOrs minés: §e" + gameProfile.getMinedGold(),
                    " ",
                    "§6§l» §eCliquez-ici pour vous téléporter à ce joueur"
            ).setName("§6§l" + gameProfile.getName()).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Player target = gameProfile.getPlayer();
            if (target == null) {
                return;
            }

            player.teleport(target.getLocation());
        }
    }
}
