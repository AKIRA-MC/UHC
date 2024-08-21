package fr.akiramc.uhc.game.listener;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;
import fr.akiramc.shared.server.protocol.queue.QueueCreatePacket;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

@RequiredArgsConstructor
public class WaitingListener implements Listener {
    private final GameEngine gameEngine;
    private final EngineGameHandler gameHandler;

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.setJoinMessage(null);

        Player player = event.getPlayer();

        if (gameHandler.getGameState() != GameState.WAITING) {
            return;
        }

        if (gameHandler.getHost() == null) {
            gameHandler.setHost(player.getUniqueId());
            gameHandler.getBlacklistHandler().initializeBlacklist(player.getUniqueId());
            gameHandler.getGameEngine().getWorldHandler().loadHologram(player.getName());

            String serverType = gameEngine.getGameHandler().isPrivateServer() ? "§c§lServeur Privé" : "§6§lServeur Public";
            player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
            player.sendMessage(" ");
            player.sendMessage(" §8» " + serverType + " §7▪ §e§l" + player.getName());
            player.sendMessage(" ");
            player.sendMessage("  §7■ §eHost: §3" + player.getName());
            player.sendMessage("  §7■ §eJeu: §c§l" + gameEngine.getModuleHandler().getCurrentModule().getGameMode().getCustomName());
            player.sendMessage(" ");
            player.sendMessage("  §7[§6§l!§7] §f§lBesoin d'aide ?");

            TextComponent textComponent = new TextComponent("  §8[§b§l▪ Commandes - Aide§8]");
            textComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{
                    new TextComponent("§8┃ §7Commandes utiles & Aide:\n"),
                    new TextComponent(" §8» §fRègles de la partie: §e/rules\n"),
                    new TextComponent(" §8» §fConfiguration: §e/host\n"),
                    new TextComponent(" §8» §fWhitelist: §e/whitelist\n"),
                    new TextComponent(" §8» §fGroupes: §e/groups\n"),
                    new TextComponent(" §8» §fAide & Infos: §e/helpop §f& §e/aide"),
            }));
            player.spigot().sendMessage(textComponent);

            player.sendMessage(" ");
            player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");

            ClientAPI.getInstance().getProtocolHandler().sendPacket(new QueueCreatePacket(API.getServerHandler().getServerId(Bukkit.getPort())));
        } else {
            GameProfile hostProfile = gameHandler.getGameEngine().getProfileHandler().getProfile(gameHandler.getHost());
            if (hostProfile == null) {
                return;
            }

            String serverType = gameEngine.getGameHandler().isPrivateServer() ? "§c§lServeur Privé" : "§6§lServeur Public";
            player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
            player.sendMessage(" ");
            player.sendMessage(" §8» " + serverType + " §7▪ §e§l" + hostProfile.getName());
            player.sendMessage(" ");
            player.sendMessage("  §7■ §eHost: §3§l" + hostProfile.getName());
            player.sendMessage("  §7■ §eJeu: §c§l" + gameEngine.getModuleHandler().getCurrentModule().getGameMode().getCustomName());
            player.sendMessage(" ");
            player.sendMessage("  §7[§6§l!§7] §f§lBesoin d'aide ?");

            Module module = gameEngine.getModuleHandler().getCurrentModule();
            String prefix = module.getCommandPrefix();
            TextComponent textComponent = new TextComponent("  §8[§b§l▪ Commandes - Aide§8]");
            textComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{
                    new TextComponent("§8┃ §7Commandes utiles & Aide:\n"),
                    new TextComponent(" §8» §fRègles de la partie: §e/rules\n"),
                    new TextComponent(" §8» §fComposition: §e/" + prefix + " compo\n"),
                    new TextComponent(" §8» §fAide & Infos: §e/helpop §f& §e/aide"),
            }));
            player.spigot().sendMessage(textComponent);

            player.sendMessage(" ");
            player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
        }

        EngineGameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
        gameProfile.setName(player.getName());

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        ProfileStaff staff = profile.getStaff();

        if (staff.isStaff()) {
            gameHandler.getWaitingSpectators().add(player.getUniqueId());
            player.setGameMode(GameMode.SPECTATOR);
            player.sendMessage(" ");
            player.sendMessage(CC.error("Vous avez rejoint la game en tant que §lstaff§c. Vous n'êtes de ce fait pas compté dans les joueurs."));
            player.sendMessage(" ");
            for (Player online : Bukkit.getOnlinePlayers()) {
                Profile onlineProfile = API.getProfileHandler().getProfile(online.getUniqueId());
                if (!onlineProfile.getStaff().isStaff()) {
                    online.hidePlayer(player);
                }
            }
        } else {
            gameHandler.getPlayers().add(event.getPlayer().getUniqueId());
            Title.sendActionBar(CC.prefix("§a" + player.getName() + " §fa rejoint la partie §8(§a" + gameHandler.getPlayers().size() + "§8/§a"
                    + gameHandler.getGameConfiguration().getSlots() + "§8)"));

            gameProfile.refreshHotbar();
        }
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Profile onlineProfile = API.getProfileHandler().getProfile(onlinePlayer.getUniqueId());
            if (!profile.getStaff().isStaff() && onlineProfile.getStaff().isStaff()) {
                player.hidePlayer(onlinePlayer);
            }
        }

        gameProfile.teleportToLobby();
    }

    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);

        if (gameHandler.getHost() == null) {
            return;
        }

        if (gameHandler.getGameState() == GameState.PLAYING && !gameHandler.getGameConfiguration().isSpectator()) {
            if (profile.hasHostAccess() || profile.getRole() != null || profile.isAlive()) {
                return;
            }

            if (API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().isModerator()) {
                return;
            }

            event.setKickMessage("Les spectateurs ne sont pas autorisés.");
            event.setResult(PlayerLoginEvent.Result.KICK_WHITELIST);
            return;
        }

        if (gameHandler.getGameState() != GameState.WAITING || gameHandler.isWhitelisted(player.getName())
                || (profile != null && profile.hasHostAccess())) {
            return;
        }

        if (gameHandler.getPlayers().size() > gameHandler.getGameConfiguration().getSlots()) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "La partie est pleine.");
            return;
        }

        Profile realProfile = ClientAPI.getInstance().getProfileHandler().getProfile(player.getUniqueId());
        if (gameHandler.isWhitelist() && !realProfile.getRanks().isModerator()) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "La whitelist est déjà activée.");
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);

        Player player = event.getPlayer();
        gameHandler.getWaitingSpectators().remove(player.getUniqueId());

        if (gameHandler.getGameState() != GameState.WAITING) {
            return;
        }

        UUID playerEditing = gameHandler.getGameConfiguration().getInventories().getInventoryEditor();
        if (playerEditing != null && playerEditing.equals(player.getUniqueId())) {
            gameHandler.getGameConfiguration().getInventories().setInventoryEditor(null);
        }

        if (gameHandler.getPlayers().contains(player.getUniqueId())) {
            gameHandler.getPlayers().remove(player.getUniqueId());
            Title.sendActionBar(CC.prefix("§c" + player.getName() + " §fa quitté la partie §8(§c" + gameHandler
                    .getPlayers().size() + "§8/§c" + gameHandler.getGameConfiguration().getSlots() + "§8)"));
        }
    }
}
