package fr.akiramc.uhc.listeners;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.GamePowerUsePlayerEvent;
import fr.akiramc.uhc.events.other.PlayerDamageByPlayerEvent;
import fr.akiramc.uhc.log.LogHandler;
import fr.akiramc.uhc.log.LogProfile;
import fr.akiramc.uhc.log.impl.FightGameProfileLog;
import fr.akiramc.uhc.log.impl.PowerGameProfileLog;
import fr.akiramc.uhc.profile.GameProfileHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.fight.EngineGameProfileFight;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

@RequiredArgsConstructor
public class LogListener implements Listener {

    private final GameEngine gameEngine;

    @EventHandler
    public void onPower(GamePowerUsePlayerEvent event) {
        Player player = event.getPlayer();

        PowerGameProfileLog log = new PowerGameProfileLog(gameEngine.getGameHandler().getDuration(), event.getPower());
        gameEngine.getLogHandler().getLogProfile(player).addLog(log);
    }

    @EventHandler
    public void onDamage(PlayerDamageByPlayerEvent event) {
        Player player = event.getPlayer();
        Player damager = event.getDamager();

        GameProfileHandler profileHandler = gameEngine.getProfileHandler();

        GameProfile playerProfile = profileHandler.getProfile(player);
        GameProfile damagerProfile = profileHandler.getProfile(damager);

        boolean isFight = playerProfile.getFight().isFighting();

        if (isFight) {
            playerProfile.getFight().onFight(player, damager);
            damagerProfile.getFight().onFight(damager, player);
            return;
        }

        damagerProfile.getFight().startFight(damager, player);
        playerProfile.getFight().startFight(player, damager);

        LogHandler logHandler = gameEngine.getLogHandler();

        LogProfile damagerLogProfile = logHandler.getLogProfile(damager);
        LogProfile playerLogProfile = logHandler.getLogProfile(player);

        FightGameProfileLog log = new FightGameProfileLog(gameEngine.getGameHandler().getDuration(), damager, player);
        damagerLogProfile.addLog(log);
        playerLogProfile.addLog(log);
        logHandler.announceLog(damager, log);
    }

}
