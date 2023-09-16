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
        super(6, false, null, false, true);
    }

    @Override
    public ItemStack getItemStack() {
        return format(Material.IRON_SWORD, "Kill Checker", ChatColor.RED, true);
    }

    @Override
    public void clicked(Player player, Player target) {

        if(target == null) {
            return;
        }

        GameProfile targetProfile = GameEngine.getInstance().getProfileHandler().getProfile(target);
        int kills = targetProfile.getKills();
        int assists = targetProfile.getAssists();

        player.sendMessage("");
        player.sendMessage(" §e§lKill Checker §f▕ §e" + target.getName());
        player.sendMessage(" ");
        player.sendMessage(" §8▪ §eKills §8- §f" + kills);
        player.sendMessage(" §8▪ §eAssists §8- §f" + assists);
        player.sendMessage(" ");

    }
}
