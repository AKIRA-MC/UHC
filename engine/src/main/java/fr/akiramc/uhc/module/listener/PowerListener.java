package fr.akiramc.uhc.module.listener;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.GamePowerOnTargetEvent;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.*;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.GameProfileHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.impl.PowerUseAlert;
import fr.akiramc.uhc.utils.PlayerUtils;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.UUID;

@RequiredArgsConstructor
public class PowerListener implements Listener {
    private final GameEngine gameEngine;
    private final GameHandler gameHandler;
    private final GameProfileHandler profileHandler;

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        GameProfile profile = profileHandler.getProfile(player);
        Role role = profile.getRole();
        ItemStack itemStack = event.getItem();

        if (itemStack == null || !itemStack.hasItemMeta() || role == null) {
            return;
        }

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            for (Power power : role.getPowers()) {
                if (!(power instanceof RightClickPower rightClickPower)) {
                    continue;
                }

                if (rightClickPower.isSimilar(itemStack)) {
                    if (rightClickPower.isCancelInteraction(player)) {
                        event.setCancelled(true);
                    }

                    boolean usePower = rightClickPower.usePower(event.getPlayer());
                    if (usePower) {
                        profile.getAlert().handleAlert(PowerUseAlert.class, true, rightClickPower);
                    }
                }
            }
        }

        if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
            for (Power power : role.getPowers()) {
                if (!(power instanceof LeftClickPower leftClickPower)) {
                    continue;
                }

                if (leftClickPower.isSimilar(itemStack)) {
                    if (leftClickPower.isCancelInteraction(player)) {
                        event.setCancelled(true);
                    }

                    boolean usePower = leftClickPower.usePower(event.getPlayer());
                    if (usePower) {
                        profile.getAlert().handleAlert(PowerUseAlert.class, true, leftClickPower);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        GameProfile profile = profileHandler.getProfile(player);
        Role role = profile.getRole();

        if (role == null) {
            return;
        }

        for (Power power : role.getPowers()) {
            if (!(power instanceof BlockPlacePower blockPlacePower)) {
                continue;
            }

            if (blockPlacePower.isSimilar(player.getItemInHand())) {
                blockPlacePower.setBlock(event.getBlock());

                boolean usePower = blockPlacePower.usePower(event.getPlayer());

                if (usePower) {
                    profile.getAlert().handleAlert(PowerUseAlert.class, true, blockPlacePower);
                }

                if (!usePower || blockPlacePower.isCancelInteraction(player)) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof Player damaged)) {
            return;
        }

        GameProfile profile = profileHandler.getProfile(player);
        Role role = profile.getRole();
        if (role == null) {
            return;
        }

        for (Power power : role.getPowers()) {
            if (power instanceof PlayerDamagePower playerDamagePower) {
                if (playerDamagePower.isSimilar(player.getItemInHand())) {
                    if (playerDamagePower.isCancelInteraction(player)) {
                        event.setCancelled(true);
                    }

                    GamePowerOnTargetEvent gamePowerOnTargetEvent = new GamePowerOnTargetEvent(player, profile, playerDamagePower,
                            profileHandler.getProfile(damaged), damaged);
                    Bukkit.getPluginManager().callEvent(gamePowerOnTargetEvent);

                    if (gamePowerOnTargetEvent.isCancelled()) {
                        playerDamagePower.setCancelled(true);
                    }
                    playerDamagePower.setTarget(damaged);
                    boolean usePower = playerDamagePower.usePower(player);
                    if (usePower) {
                        profile.getAlert().handleAlert(PowerUseAlert.class, true, playerDamagePower);
                    }
                }
            }

            if (power instanceof LeftClickPower leftClickPower) {
                if (leftClickPower.isSimilar(player.getItemInHand())) {
                    if (leftClickPower.isCancelInteraction(player)) {
                        event.setCancelled(true);
                    }

                    boolean usePower = leftClickPower.usePower(player);
                    if (usePower) {
                        profile.getAlert().handleAlert(PowerUseAlert.class, true, leftClickPower);
                    }
                }
            }

            if (power instanceof LeftClickPlayerPower leftClickPlayerPower) {
                if (leftClickPlayerPower.isSimilar(player.getItemInHand())) {
                    if (leftClickPlayerPower.isCancelInteraction(player)) {
                        event.setCancelled(true);
                    }

                    leftClickPlayerPower.setTarget((Player) event.getEntity());
                    boolean usePower = leftClickPlayerPower.usePower(player);
                    if (usePower) {
                        profile.getAlert().handleAlert(PowerUseAlert.class, true, leftClickPlayerPower);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInteractAtPlayer(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        GameProfile profile = profileHandler.getProfile(player);
        Role role = profile.getRole();

        if (role == null) {
            return;
        }

        for (Power power : role.getPowers()) {
            if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                if (!(power instanceof RightClickPlayerPower rightClickPlayerPower) || !rightClickPlayerPower.isSimilar(event.getItem())) {
                    continue;
                }

                boolean foundTarget = false;
                for (UUID uuid : gameHandler.getPlayers()) {
                    Player target = Bukkit.getPlayer(uuid);
                    if (target == null || !target.getWorld().getName().equals(player.getWorld().getName()) || !PlayerUtils.isLookingAt(player, target)
                            || target.getLocation().distance(player.getLocation()) > rightClickPlayerPower.getDistance()) {
                        continue;
                    }

                    if (target.getGameMode() != GameMode.SURVIVAL) {
                        continue;
                    }

                    foundTarget = true;
                    if (rightClickPlayerPower.isCancelInteraction(player)) {
                        event.setCancelled(true);
                    }

                    GamePowerOnTargetEvent gamePowerOnTargetEvent = new GamePowerOnTargetEvent(player, profile, rightClickPlayerPower,
                            profileHandler.getProfile(target), target);
                    Bukkit.getPluginManager().callEvent(gamePowerOnTargetEvent);

                    if (gamePowerOnTargetEvent.isCancelled()) {
                        rightClickPlayerPower.setCancelled(true);
                    }
                    rightClickPlayerPower.setTarget(target);
                    boolean usePower = rightClickPlayerPower.usePower(event.getPlayer());
                    if (usePower) {
                        profile.getAlert().handleAlert(PowerUseAlert.class, true, rightClickPlayerPower);
                    }
                    break;
                }

                if (!foundTarget && rightClickPlayerPower.isSendMissMessage()) {
                    player.sendMessage(CC.error("Vous ne visez aucun joueur."));
                }
            }

            if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
                if (!(power instanceof LeftClickPlayerPower leftClickPlayerPower) || !leftClickPlayerPower.isSimilar(event.getItem())) {
                    continue;
                }

                boolean foundTarget = false;
                for (UUID uuid : gameHandler.getPlayers()) {
                    Player target = Bukkit.getPlayer(uuid);
                    if (target == null || !target.getWorld().getName().equals(player.getWorld().getName()) || !PlayerUtils.isLookingAt(player, target)
                            || target.getLocation().distance(player.getLocation()) > leftClickPlayerPower.getDistance()) {
                        continue;
                    }

                    if (target.getGameMode() != GameMode.SURVIVAL) {
                        continue;
                    }

                    foundTarget = true;

                    if (leftClickPlayerPower.isCancelInteraction(player)) {
                        event.setCancelled(true);
                    }

                    GamePowerOnTargetEvent gamePowerOnTargetEvent = new GamePowerOnTargetEvent(player, profile, leftClickPlayerPower,
                            profileHandler.getProfile(target), target);
                    Bukkit.getPluginManager().callEvent(gamePowerOnTargetEvent);

                    if (gamePowerOnTargetEvent.isCancelled()) {
                        leftClickPlayerPower.setCancelled(true);
                    }
                    leftClickPlayerPower.setTarget(target);
                    boolean usePower = leftClickPlayerPower.usePower(event.getPlayer());
                    if (usePower) {
                        profile.getAlert().handleAlert(PowerUseAlert.class, true, leftClickPlayerPower);
                    }
                    break;
                }

                if (!foundTarget && leftClickPlayerPower.isSendMissMessage()) {
                    player.sendMessage(CC.error("Vous ne visez aucun joueur."));
                }
            }
        }
    }

    @EventHandler
    public void onLaunch(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();
        if (!(projectile.getShooter() instanceof Player player)) {
            return;
        }

        GameProfile profile = profileHandler.getProfile(player);
        Role role = profile.getRole();

        if (role == null) {
            return;
        }

        for (Power power : role.getPowers()) {
            if (power instanceof ProjectilePlayerHitPower projectilePlayerHitPower) {
                if (!projectilePlayerHitPower.isSimilar(player.getItemInHand())) {
                    continue;
                }

                boolean usePower = projectilePlayerHitPower.usePower(player);

                if (usePower) {
                    projectile.setMetadata("power_" + projectilePlayerHitPower.getClass().getSimpleName(), new FixedMetadataValue(gameEngine, true));
                    profile.getAlert().handleAlert(PowerUseAlert.class, true, projectilePlayerHitPower);
                } else {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onProjectileEntityHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getDamager() instanceof Projectile projectile) ||
                !(projectile.getShooter() instanceof Player shooter)) {
            return;
        }

        GameProfile profile = profileHandler.getProfile(shooter);
        Role role = profile.getRole();

        if (role == null) {
            return;
        }

        for (Power power : role.getPowers()) {
            if (!(power instanceof ProjectilePlayerHitPower projectilePlayerHitPower) ||
                    !projectile.hasMetadata("power_" + projectilePlayerHitPower.getClass().getSimpleName())) {
                continue;
            }

            if (!projectilePlayerHitPower.isTargetCanBeNull(shooter)) {
                projectile.remove();
                if (projectilePlayerHitPower.isCancelInteraction(player)) {
                    event.setCancelled(true);
                }

                projectilePlayerHitPower.onHit(shooter, player, projectile);
            }
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();

        if (!(projectile.getShooter() instanceof Player shooter)) {
            return;
        }

        GameProfile profile = profileHandler.getProfile(shooter);
        Role role = profile.getRole();

        if (role == null) {
            return;
        }

        for (Power power : role.getPowers()) {
            if (!(power instanceof ProjectilePlayerHitPower projectileHitPower) ||
                    !projectile.hasMetadata("power_" + projectileHitPower.getClass().getSimpleName())) {
                continue;
            }

            if (projectileHitPower.isTargetCanBeNull(shooter)) {
                projectileHitPower.onHit(shooter, null, projectile);
            }
        }
    }
}
