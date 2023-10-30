package fr.akiramc.uhc.profile.info.log;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.log.AbstractGameProfileLog;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class FightGameProfileLog extends AbstractGameProfileLog {

    public static final ItemStack DISPLAY = new ItemStack(Material.IRON_SWORD);

    public FightGameProfileLog(long time, Player damager, Player player) {
        super(time, DISPLAY);
        registerPlaceholders(damager, player);
    }

    private void registerPlaceholders(Player damager, Player player) {
        GameProfile playerProfile = GameAPI.getProfileHandler().getProfile(player);
        GameProfile damagerProfile = GameAPI.getProfileHandler().getProfile(damager);

        addPlaceholder(new PlaceholderLogValue("damager", "Attaquant", damager.getName()));
        addPlaceholder(new PlaceholderLogValue("damager_health", "Vie", damager.getHealth() + " §8(§e" + damagerProfile.getAbsorptionHearts() + "§8)" + " §8(§c" + damager.getMaxHealth() + "§8)"));

        addPlaceholder(new PlaceholderLogValue("player", "Joueur", player.getName()));
        addPlaceholder(new PlaceholderLogValue("player_health", "Vie", player.getHealth() + " §8(§e" + playerProfile.getAbsorptionHearts() + "§8)" + " §8(§c" + player.getMaxHealth() + "§8)"));
    }

}
