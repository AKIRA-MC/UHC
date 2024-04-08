package fr.akiramc.uhc.log.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.log.AbstractLog;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class FightGameProfileLog extends AbstractLog {
    public static final ItemStack DISPLAY = new ItemStack(Material.IRON_SWORD);
    private final GameEngine gameEngine;

    public FightGameProfileLog(GameEngine gameEngine, long time, Player damager, Player player) {
        super(time, DISPLAY, "§c" + damager.getName() + " §7a attaqué §c" + player.getName() + "§7.");
        this.gameEngine = gameEngine;
        registerPlaceholders(damager, player);
    }

    private void registerPlaceholders(Player damager, Player player) {
        GameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
        GameProfile damagerProfile = gameEngine.getProfileHandler().getProfile(damager);

        addPlaceholder(new PlaceholderLogValue("damager", "Attaquant", damager.getName()));
        addPlaceholder(new PlaceholderLogValue("damager_health", "Vie (Attaquant)", (int) damager.getHealth() +
                " §8(§e" + (int) damagerProfile.getAbsorptionHearts() + "§8)" + " §8(§c" + (int) damager.getMaxHealth() + "§8)"));

        addPlaceholder(new PlaceholderLogValue("player", "Joueur", player.getName()));
        addPlaceholder(new PlaceholderLogValue("player_health", "Vie (Joueur)", (int) player.getHealth() +
                " §8(§e" + (int) playerProfile.getAbsorptionHearts() + "§8)" + " §8(§c" + (int) player.getMaxHealth() + "§8)"));
    }
}
