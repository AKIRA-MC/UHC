package fr.akiramc.uhc.listeners;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.GamePowerUsePlayerEvent;
import fr.akiramc.uhc.events.other.PlayerDamageByPlayerEvent;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.log.PowerGameProfileLog;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

@RequiredArgsConstructor
public class LogListener implements Listener {

    private final GameEngine gameEngine;

    @EventHandler
    public void onDamage(PlayerDamageByPlayerEvent event){
        Player player = event.getPlayer();
        Player damager = event.getDamager();

        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
    }

}
