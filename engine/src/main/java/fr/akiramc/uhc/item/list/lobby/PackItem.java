package fr.akiramc.uhc.item.list.lobby;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.Item;
import fr.akiramc.uhc.module.menu.pack.PackMenu;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class PackItem extends Item {
    private final GameEngine gameEngine;

    private final ItemStack itemStack = format(Material.PAINTING, "Ressource Pack", ChatColor.RED, true);

    public PackItem(GameEngine gameEngine) {
        super(4, false, false, false);
        this.gameEngine = gameEngine;
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }

    @Override
    public void clicked(Player player, Player target) {
        if (gameEngine.getModuleHandler().getPack() == null) {
            player.sendMessage(CC.prefix("§cIl n'y a pas de ressource pack disponible pour le moment.", CC.GAME_PREFIX));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new PackMenu(gameEngine));
    }
}
