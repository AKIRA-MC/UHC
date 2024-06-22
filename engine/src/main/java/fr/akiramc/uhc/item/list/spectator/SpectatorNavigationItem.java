package fr.akiramc.uhc.item.list.spectator;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.Item;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.menu.SpectatorViewPlayersCommand;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class SpectatorNavigationItem extends Item {
    private final GameEngine gameEngine;

    private final ItemStack itemStack = format(Material.COMPASS, "Spectateur", ChatColor.GOLD, false);

    public SpectatorNavigationItem(GameEngine gameEngine) {
        super(0, false, true, false);
        this.gameEngine = gameEngine;
    }

    @Override
    public void clicked(Player player, Player target) {
        EngineGameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (profile.isAlive()) {
            player.sendMessage(CC.error("Vous devez être spectateur pour faire cette commande."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new SpectatorViewPlayersCommand(gameEngine, profile.isHideDeadPlayers()));
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }
}
