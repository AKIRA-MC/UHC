package fr.akiramc.uhc.game.listener;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.game.team.Team;
import fr.akiramc.uhc.game.whitelist.EngineWhitelistAutoInfo;
import fr.akiramc.uhc.game.whitelist.EngineWhitelistHandler;
import fr.akiramc.uhc.game.whitelist.WhitelistHandler;
import fr.akiramc.uhc.game.whitelist.auto.hostmc.HostMCGame;
import fr.akiramc.uhc.game.whitelist.auto.hostmc.HostMCPlayer;
import fr.akiramc.uhc.game.whitelist.auto.info.HostMCInfo;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.pack.ModulePack;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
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

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        ModulePack modulePack = gameEngine.getModuleHandler().getPack();

        if (gameHandler.getHost() == null) {
            gameHandler.setHost(player.getUniqueId());
            gameHandler.loadGame(player.getUniqueId());

            Mode mode = API.getModeHandler().getMode(module.getModeId());

            String serverType = gameEngine.getGameHandler().isPrivateServer() ? "§c§lServeur Privé" : "§6§lServeur Public";
            player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
            player.sendMessage();
            player.sendMessage(" §8» " + serverType + " §7▪ §e§l" + player.getName());
            player.sendMessage();
            player.sendMessage("  §7■ §eHost: §3" + player.getName());
            player.sendMessage("  §7■ §eJeu: §c§l" + mode.getName());
            player.sendMessage();
            player.sendMessage(" §7[§a§l?§7] §f§lBesoin de plus d'informations ?");

            TextComponent component = new TextComponent(" §2[§a☰ Document§2]");
            component.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, module.getDocumentURL()));
            component.setHoverEvent(CC.hover("§eClique pour ouvrir le document"));

            if (modulePack != null) {
                TextComponent packComponent = new TextComponent(" §3[§b✎ Texture Pack§3]");
                packComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + module.getCommandPrefix() + " pack"));
                packComponent.setHoverEvent(CC.hover("§eClique pour mettre à jour le pack de texture"));
                component.addExtra(packComponent);
            }

            TextComponent helpComponent = new TextComponent(" §6[§e▪ Commandes§6]");
            helpComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/host"));
            helpComponent.setHoverEvent(CC.hover("§eClique pour voir les commandes utiles"));
            component.addExtra(helpComponent);

            player.spigot().sendMessage(component);

            player.sendMessage();
            player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
        } else {
            GameProfile hostProfile = gameHandler.getGameEngine().getProfileHandler().getProfile(gameHandler.getHost());
            if (hostProfile == null) {
                return;
            }

            Mode mode = API.getModeHandler().getMode(gameEngine.getModuleHandler().getCurrentModule().getModeId());

            String serverType = gameEngine.getGameHandler().isPrivateServer() ? "§c§lServeur Privé" : "§6§lServeur Public";
            player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
            player.sendMessage(" ");
            player.sendMessage(" §8» " + serverType + " §7▪ §e§l" + hostProfile.getName());
            player.sendMessage(" ");
            player.sendMessage("  §7■ §eHost: §3§l" + hostProfile.getName());
            player.sendMessage("  §7■ §eJeu: §c§l" + mode.getName());
            player.sendMessage(" ");
            player.sendMessage(" §7[§a§l?§7] §f§lBesoin de plus d'informations ?");

            TextComponent component = new TextComponent(" §2[§a☰ Document§2]");
            component.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, module.getDocumentURL()));
            component.setHoverEvent(CC.hover("§eClique pour ouvrir le document"));

            if (modulePack != null) {
                TextComponent packComponent = new TextComponent(" §3[§b✎ Texture Pack§3]");
                packComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + module.getCommandPrefix() + " pack"));
                packComponent.setHoverEvent(CC.hover("§eClique pour mettre à jour le pack de texture"));
                component.addExtra(packComponent);
            }

            TextComponent helpComponent = new TextComponent(" §6[§e▪ Aide§6]");
            helpComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/aide"));
            helpComponent.setHoverEvent(CC.hover("§eClique pour voir les commandes utiles"));
            component.addExtra(helpComponent);

            player.spigot().sendMessage(component);

            player.sendMessage(" ");
            player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
        }

        EngineGameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
        gameProfile.setName(player.getName());

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        ProfileStaff staff = profile.getStaff();

        EngineWhitelistHandler whitelistHandler = gameHandler.getWhitelistHandler();
        EngineWhitelistAutoInfo whitelistAutoInfo = whitelistHandler.getWhitelistAutoInfo();
        HostMCGame whitelistedGame = whitelistAutoInfo.getWhitelistedGame();

        if (staff.isStaff()) {
            gameHandler.getWaitingSpectators().add(player.getUniqueId());
            player.setGameMode(GameMode.SPECTATOR);
            player.sendMessage(" ");
            player.sendMessage(CC.prefix("§cTu as rejoint la partie en tant que spectateur.", CC.STAFF_PREFIX));
            player.sendMessage(" ");
            for (Player online : Bukkit.getOnlinePlayers()) {
                Profile onlineProfile = API.getProfileHandler().getProfile(online.getUniqueId());
                if (!onlineProfile.getStaff().isStaff()) {
                    online.hidePlayer(player);
                }
            }
        } else {
            HostMCPlayer whitelistedPlayer = whitelistedGame == null ? null : whitelistedGame.getPlayer(player.getUniqueId());

            if (whitelistedPlayer != null && whitelistedPlayer.isModerator()) {
                gameHandler.getWaitingSpectators().add(player.getUniqueId());
                player.setGameMode(GameMode.SPECTATOR);
                player.sendMessage(" ");
                player.sendMessage(CC.prefix("§cTu as rejoint la partie en tant que spectateur.", CC.STAFF_PREFIX));
                player.sendMessage(" ");
            } else {
                gameHandler.getPlayers().add(event.getPlayer().getUniqueId());
                Title.sendActionBar("§a" + player.getName() + " §fa rejoint la partie §7(§e" + gameHandler.getPlayers().size() + "§7/§e"
                        + gameHandler.getGameConfiguration().getSlots() + "§7)");
                gameProfile.refreshHotbar();
            }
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

        WhitelistHandler whitelistHandler = gameHandler.getWhitelistHandler();
        if (gameHandler.getGameState() != GameState.WAITING || whitelistHandler.isWhitelisted(player.getName())
                || (profile != null && profile.hasHostAccess())) {
            return;
        }

        Profile realProfile = ClientAPI.getInstance().getProfileHandler().getProfile(player.getUniqueId());
        if ((gameHandler.getPlayers().size() > gameHandler.getGameConfiguration().getSlots()) && !realProfile.getStaff().isStaff()) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "La partie est pleine.");
            return;
        }

        if (whitelistHandler.isWhitelist() && !realProfile.getRanks().isModerator()) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "La partie est en whitelist.");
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
            Title.sendActionBar("§c" + player.getName() + " §fa quitté la partie §7(§e" + gameHandler
                    .getPlayers().size() + "§7/§e" + gameHandler.getGameConfiguration().getSlots() + "§7)");
        }

        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
        Team team = gameProfile.getTeam();
        if (team != null) {
            gameProfile.setTeam(null);
            gameProfile.setOriginalTeam(null);
        }
    }
}
