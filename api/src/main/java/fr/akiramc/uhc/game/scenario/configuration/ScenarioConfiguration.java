package fr.akiramc.uhc.game.scenario.configuration;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public interface ScenarioConfiguration {
    String getName();

    String toString();

    ItemStack getItem();

    List<String> getDescription();

    default ChatColor getColor() {
        return ChatColor.AQUA;
    }

    default ItemStack toItemStack() {
        List<String> lore = new ArrayList<>(this.getDescription());
        lore.add(" ");
        lore.add(" §a▪ §fValeur actuelle: §e" + this.getColor() + this);
        lore.add(" ");
        lore.add("§6§l» §eCliquez-ici pour changer");

        return new ItemBuilder(this.getItem().clone()).setName("§6§l" + this.getName()).setLore(lore).toItemStack();
    }
}
