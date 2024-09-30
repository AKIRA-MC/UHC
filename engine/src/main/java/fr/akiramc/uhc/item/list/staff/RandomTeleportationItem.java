package fr.akiramc.uhc.item.list.staff;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.Item;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class RandomTeleportationItem extends Item {
    private final GameEngine gameEngine;

    private final ItemStack itemStack = format(Material.WATCH, "Joueur Aléatoire", ChatColor.DARK_AQUA, false);

    public RandomTeleportationItem(GameEngine gameEngine) {
        super(0, false, false, true);
        this.gameEngine = gameEngine;
    }

    @Override
    public void clicked(Player player, Player target) {
        List<Player> validPlayers = new ArrayList<>(gameEngine.getGameHandler().getPlayers().stream()
                .filter(uuid -> !uuid.equals(player.getUniqueId()))
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .toList());
        if (validPlayers.isEmpty()) {
            player.sendMessage(CC.prefix("§cIl n'y a aucun joueur en vie.", CC.UHC_PREFIX));
            return;
        }

        Collections.shuffle(validPlayers);

        Player targetPlayer = validPlayers.get(0);

        player.teleport(targetPlayer);
        player.sendMessage(CC.prefix("Téléportation sur le joueur §b" + targetPlayer.getName() + "§f.", CC.UHC_PREFIX));
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }
}
