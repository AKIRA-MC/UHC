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
        super(5, false, "diamonds", false, true);
    }

    @Override
    public ItemStack getItemStack() {
        return format(Material.DIAMOND_HOE, "Diamond Checker", ChatColor.AQUA, true);
    }


}
