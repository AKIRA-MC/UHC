package fr.rhodless.uhc.listeners;

import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;


/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@RequiredArgsConstructor
public class GlobalListener implements Listener {
    private final GameEngine plugin;

    @EventHandler(priority = EventPriority.HIGHEST)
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

        if (!plugin.getGameHandler().isChat()) {
            event.setCancelled(true);
            player.sendMessage(CC.error("Le chat est actuellement désactivé"));
            return;
        }

        String prefix = profile.hasHostAccess() ? "§e§lSTAFF §e" : "§7";
        ChatColor chatColor = profile.hasHostAccess() ? ChatColor.WHITE : ChatColor.GRAY;
        event.setFormat(prefix + "%1$s §8» " + chatColor + "%2$s");
    }
}
