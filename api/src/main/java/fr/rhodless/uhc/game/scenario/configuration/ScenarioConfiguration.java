package fr.rhodless.uhc.game.scenario.configuration;

import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public abstract class ScenarioConfiguration {
    public abstract String getName();

    public abstract String toString();

    public abstract ItemStack getItem();

    public abstract List<String> getDescription();

    public ChatColor getColor() {
        return ChatColor.AQUA;
    }

    public abstract void onClick(Menu oldMenu, Player player);

    public ItemStack toItemStack() {
        List<String> lore = new ArrayList<>(this.getDescription());
        lore.add(" ");
        lore.add("§8▎ §fValeur actuelle: §e" + this.getColor() + this);
        lore.add(" ");
        lore.add("§6§l» §eCliquez-ici pour changer");

        return new ItemBuilder(this.getItem().clone()).setName("§e§l" + this.getName()).setLore(lore).toItemStack();
    }
}
