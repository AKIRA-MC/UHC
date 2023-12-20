package fr.akiramc.uhc.item.list.staff;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.Item;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class KillCheckerItem extends Item {
    public KillCheckerItem() {
        super(7, false, null, false, true);
    }

    @Override
    public ItemStack getItemStack() {
        return format(Material.IRON_SWORD, "Kill Checker", ChatColor.RED, true);
    }

    @Override
    public void clicked(Player player, Player target) {
        if (target == null) {
            return;
        }

        GameProfile targetProfile = GameEngine.getInstance().getProfileHandler().getProfile(target);
        int kills = targetProfile.getKills();
        int assists = targetProfile.getAssists();

        player.sendMessage("§8§m+----------------------------------------+");
        player.sendMessage(CC.prefix("§fKills checker §a" + target.getName()));
        player.sendMessage(" ");
        player.sendMessage(" §8» §7Kills : §e" + kills);
        player.sendMessage(" §8» §7Assist : §e" + assists);
        player.sendMessage("§8§m+----------------------------------------+");

    }
}
