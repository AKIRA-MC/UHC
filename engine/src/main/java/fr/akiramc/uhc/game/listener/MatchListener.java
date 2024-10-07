package fr.akiramc.uhc.game.listener;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.GameDeathPlayerEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;


@RequiredArgsConstructor
public class MatchListener implements Listener {
    private final GameEngine gameEngine;

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        Player damager;
        if (event.getDamager() instanceof Arrow arrow && arrow.getShooter() instanceof Player tmpDamager) {
            damager = tmpDamager;
        } else if (event.getDamager() instanceof Player tmpDamager) {
            damager = tmpDamager;
        } else {
            return;
        }

        GameProfile damagerGameProfile = GameAPI.getProfileHandler().getProfile(damager);
        GameProfile playerGameProfile = GameAPI.getProfileHandler().getProfile(player);

        if (damagerGameProfile == null || playerGameProfile == null) {
            return;
        }

        if (event.getDamager() instanceof Arrow) {
            damagerGameProfile.setArrowsHit(damagerGameProfile.getArrowsHit() + 1);
        }

        damagerGameProfile.setDamageDealt(damagerGameProfile.getDamageDealt() + event.getFinalDamage());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        GameProfile playerProfile = GameAPI.getProfileHandler().getProfile(player);
        playerProfile.setDamageTaken(playerProfile.getDamageTaken() + event.getFinalDamage());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Arrow arrow)) {
            return;
        }

        if (!(arrow.getShooter() instanceof Player player)) {
            return;
        }

        GameProfile playerProfile = GameAPI.getProfileHandler().getProfile(player);
        playerProfile.setArrowsShot(playerProfile.getArrowsShot() + 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = event.getItem();

        if (itemStack.getType().equals(Material.GOLDEN_APPLE)) {

            GameProfile playerProfile = GameAPI.getProfileHandler().getProfile(player);
            playerProfile.setGoldenApplesEaten(playerProfile.getGoldenApplesEaten() + 1);
        }
    }
}
