package fr.akiramc.uhc.world.listener;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.scenario.list.MysteryTeamsScenario;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.game.team.Team;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.UUID;

@RequiredArgsConstructor
public class GlobalListener implements Listener {
    private final GameEngine gameEngine;
    private final GameHandler gameHandler;

    @EventHandler(priority = EventPriority.LOW)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        GameState gameState = gameEngine.getGameHandler().getGameState();
        if (!profile.isAlive() && gameState == GameState.PLAYING) {
            event.setCancelled(true);
            if (!gameEngine.getGameHandler().getGameConfiguration().isSpectator()) {
                player.sendMessage(CC.prefix("§cLe chat des spectateurs est désactivé", CC.UHC_PREFIX));
                return;
            }

            String spectatorMessage = "§7§lSPEC.§7 " + player.getName() + " §8§l» §f" + event.getMessage();

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                GameProfile onlineProfile = gameEngine.getProfileHandler().getProfile(onlinePlayer);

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
            return;
        }

        if (gameEngine.getModuleHandler().getCurrentModule().hasTeam()) {
            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
            Team team = gameProfile.getTeam();
            if (team == null) {
                return;
            }

            String message = event.getMessage();
            boolean teamChat = gameEngine.getGameHandler().getGameState() != GameState.WAITING && !message.startsWith("!");
            MysteryTeamsScenario mysteryTeamsScenario = gameEngine.getGameHandler().getScenarioHandler().getEnabledScenario(MysteryTeamsScenario.class);
            if (mysteryTeamsScenario != null) {
                return;
            }

            if (!teamChat && message.startsWith("!")) {
                message = message.substring(1);
            }
            if (teamChat) {
                event.setCancelled(true);

                for (GameProfile member : team.getMembers()) {
                    if (member.isAlive()) {
                        Player target = Bukkit.getPlayer(member.getUniqueId());
                        if (target != null) {
                            target.sendMessage(team.getPrefix() + player.getName() + " §8§l» §7" + message);
                        }
                    }
                }
            } else {
                boolean hasGlobalPrefix = gameEngine.getGameHandler().getGameState() != GameState.WAITING;
                String prefix = team.getPrefix();
                event.setCancelled(true);
                Bukkit.broadcastMessage((hasGlobalPrefix ? "§f(Global) " : "") + prefix + player.getName() + " §8§l» §f" + message);
            }
        }
    }
}
