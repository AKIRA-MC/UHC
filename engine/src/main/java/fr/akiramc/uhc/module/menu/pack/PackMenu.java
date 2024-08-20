package fr.akiramc.uhc.module.menu.pack;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.pack.ModulePack;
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
public class PackMenu extends GlassMenu {
    private final GameEngine gameEngine;

    @Override
    public String getTitle(Player player) {
        return "Ressource Pack";
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        ModulePack modulePack = gameEngine.getModuleHandler().getPack();

        if (modulePack != null) {
            buttons.put(12, new ApplyPackButton(modulePack));
            buttons.put(14, new PreviewItemButton(modulePack.getItemStack()));
        }

        buttons.put(22, new Button() {
            @Override
            public ItemStack getItem(Player player) {
                return new ItemStack(Material.AIR);
            }
        });

        return buttons;
    }

    @RequiredArgsConstructor
    private static class ApplyPackButton extends Button {
        private final ModulePack modulePack;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Heads.VALIDATE.createItemStack(player));
            builder.setName("§a§lAppliquer");

            List<String> lore = List.of(
                    "§7Permet d'§eappliquer §7le",
                    "§7pack de §btexture§7 du mode.",
                    " ",
                    CC.CLICK_ME
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            player.closeInventory();
            player.setResourcePack(modulePack.getUrl());

            if (modulePack.getItemStack() != null) {
                Module module = GameAPI.getModuleHandler().getCurrentModule();
                player.sendMessage(CC.error("Vous pouvez afficher l'aperçu du pack de textures avec la commande /" + module.getCommandPrefix() +
                        " pack. Si l'aperçu ne s'affiche pas, cela signifie que vous n'autorisez pas" +
                        " les ressources externes dans vos paramètres de serveur. Pour y remédier, sélectionnez le serveur," +
                        " cliquez sur 'Modifier', puis réglez l'option 'Pack de Ressources' sur 'Activé' ou 'Demander'."));
            }
        }
    }

    @RequiredArgsConstructor
    private static class PreviewItemButton extends Button {
        private final ItemStack previewItem;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(previewItem == null ? new ItemStack(Material.BARRIER) : previewItem);
            builder.setName(previewItem == null ? "§c§lAucun aperçu" : "§b§lAperçu");

            List<String> lore = new ArrayList<>(List.of(
                    "§7Permet de §evoir §7l'aperçu",
                    "§7du pack de §btexture§7.",
                    " "
            ));

            if (previewItem != null) {
                lore.add("§4⚠ §cSi l'aperçu ne s'affiche pas,");
                lore.add("  §ccela peut être dû à une mauvaise");
                lore.add("  §cversion du pack de textures.");
                lore.add(" ");
            }

            lore.add("§4§l» §c§mCliquez-ici pour y accéder");

            builder.setLore(lore);
            return builder.toItemStack();
        }
    }
}
