package fr.akiramc.uhc.world.listener;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

@RequiredArgsConstructor
public class GlobalListener implements Listener {
    private final GameEngine gameEngine;
    private final GameHandler gameHandler;

    @EventHandler(priority = EventPriority.LOW)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        GameState gameState = gameEngine.getGameHandler().getGameState();
        if (!profile.isAlive()) {
            event.setCancelled(true);
            String spectatorMessage = "§7[Spectateur] " + player.getName() + " §8» §f" + event.getMessage();

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                GameProfile onlineProfile = gameEngine.getProfileHandler().getProfile(onlinePlayer);

                if (gameState != GameState.PLAYING || gameHandler.getWinHandler().isWon()) {
                    onlinePlayer.sendMessage(spectatorMessage);
                    continue;
                }

                if (!onlineProfile.isAlive()) {
                    onlinePlayer.sendMessage(spectatorMessage);
                }
            }
            return;
        }

        if (event.isCancelled()) {
            return;
        }

        if (!gameHandler.isChat()) {
            event.setCancelled(true);
            player.sendMessage(CC.prefix("§cLe chat est actuellement désactivé", CC.UHC_PREFIX));
        }
    }
}
