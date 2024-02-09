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
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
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

            player.sendMessage("§8§m+----------------------------------------+");
            player.sendMessage(CC.prefix("§fBienvenue sur votre §aserveur§f."));
            player.sendMessage(" ");
            player.sendMessage(" §8» §fCommandes d'hosts : §e/host");
            player.sendMessage(" §8» §fGérer la whitelist : §e/whitelist");
            player.sendMessage(" §8» §fGérer les groupes : §e/group");
            player.sendMessage("§8§m+----------------------------------------+");
            player.sendMessage("§4⚠ §fLe §eMumble Link§f prend environ §c3 minutes §fà se créer. Il est conseillé de le créer le plus " +
                    "§atôt§f possible");

            ClientAPI.getInstance().getProtocolHandler().sendPacket(new QueueCreatePacket(API.getServerHandler().getServerId(Bukkit.getPort())));
        } else {
            GameProfile hostProfile = gameHandler.getGameEngine().getProfileHandler().getProfile(gameHandler.getHost());
            if (hostProfile == null) {
                return;
            }

            player.sendMessage("§8§m+----------------------------------------+");
            player.sendMessage(CC.prefix("§fBienvenue sur le serveur de §c" + hostProfile.getName() + "§F."));
            player.sendMessage(" ");
            player.sendMessage(" §8» §fMode de jeu : §c" + gameEngine.getModuleHandler().getCurrentModule().getDisplayName());
            player.sendMessage(" §8» §fRègles de la partie : §e/rules");
            player.sendMessage(" §8» §fScénarios : §e/scenarios");
            player.sendMessage(" §8» §fAide & infos : §e/helpop §7& §e/aide");
            player.sendMessage("§8§m+----------------------------------------+");
        }

        EngineGameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
        gameProfile.setName(player.getName());

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        ProfileStaff staff = profile.getStaff();

        if (staff.isStaff()) {
            gameHandler.getWaitingSpectators().add(player.getUniqueId());
            Bukkit.getOnlinePlayers().forEach(online -> online.hidePlayer(player));
        } else {
            gameHandler.getPlayers().add(event.getPlayer().getUniqueId());
            Title.sendActionBar(CC.prefix("§a" + player.getName() + " §fa rejoint la partie §8(§a" + gameHandler.getPlayers().size() + "§8/§a"
                    + gameHandler.getGameConfiguration().getSlots() + "§8)"));

            gameProfile.refreshHotbar();
        }
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (gameHandler.getWaitingSpectators().contains(onlinePlayer.getUniqueId())) {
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
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "Il semblerait que la partie soit pleine.");
            return;
        }

        Profile realProfile = ClientAPI.getInstance().getProfileHandler().getProfile(player.getUniqueId());
        if (gameHandler.getGameConfiguration().isWhitelist() && !realProfile.getRanks().isModerator()) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "Il semblerait que la whitelist soit activée.");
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
