package fr.akiramc.uhc.item.list.staff;

import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.bukkit.util.block.BlockLocation;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.List;

public class DiamondCheckerItem extends Item {

    public DiamondCheckerItem() {
        super(5, false, null, false, true);
    }

    @Override
    public ItemStack getItemStack() {
        return format(Material.DIAMOND_HOE, "Diamond Checker", ChatColor.AQUA, true);
    }

    @Override
    public void clicked(Player player) {

        Location location = player.getLocation().clone();

        Cuboid cuboid = new Cuboid(location.clone().add(-1, 0, -1), location.clone().add(0, 1, 0));
        for (BlockLocation blockLocation : cuboid.getBlockList()) {
            Block block = blockLocation.getBlock();
            block.setType(Material.DIAMOND_ORE);
            block.setMetadata("fake_ore", new FixedMetadataValue(GameEngine.getInstance(), true));
        }

        player.sendMessage(CC.prefix("Vous avez généré des §adiamants §fautour de vous."));
    }
}
