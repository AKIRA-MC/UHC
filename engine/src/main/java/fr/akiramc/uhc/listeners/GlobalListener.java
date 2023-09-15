package fr.akiramc.uhc.listeners;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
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

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPreTalk(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        if (!profile.isAlive()) {
            event.setCancelled(true);
            String spectatorMessage = "§7[Spectateur] " + player.getName() + " §8» §f" + event.getMessage();

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                GameProfile onlineProfile = GameAPI.getProfileHandler().getProfile(onlinePlayer);
                if (!onlineProfile.isAlive()) {
                    onlinePlayer.sendMessage(spectatorMessage);
                }
            }
            return;
        }

        if (event.isCancelled()) {
            return;
        }

        if (!gameEngine.getGameHandler().isChat()) {
            event.setCancelled(true);
            player.sendMessage(CC.error("Le chat est actuellement désactivé"));
            return;
        }

        String prefix = profile.hasHostAccess() ? "§e§lSTAFF §e" : "§7";
        ChatColor chatColor = profile.hasHostAccess() ? ChatColor.WHITE : ChatColor.GRAY;
        event.setFormat(prefix + "%1$s §8» " + chatColor + "%2$s");
    }
}
