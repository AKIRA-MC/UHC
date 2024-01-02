package fr.akiramc.uhc.game.win;

import fr.akiramc.bukkit.command.impl.StopCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.API;
import fr.akiramc.shared.server.ServerHandler;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.module.win.WinHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.util.Vector;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
@Setter
public class EngineWinHandler implements WinHandler {
    private final static SecureRandom RANDOM = new SecureRandom();
    private final GameHandler gameHandler;

    private boolean won = false;

    public EngineWinHandler(GameHandler gameHandler) {
        this.gameHandler = gameHandler;
    }

    @Override
    public void attemptWin() {
        if (won)
            return;

        // define all the numbers in the camp
        HashMap<Camp, Integer> camps = new HashMap<>();
        for (UUID uuid : gameHandler.getPlayers()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null)
                continue;

            Role role = GameAPI.getProfileHandler().getProfile(player).getRole();
            if (role != null && GameAPI.getProfileHandler().getProfile(player).getCamp() != null) {
                camps.put(GameAPI.getProfileHandler().getProfile(player).getCamp(),
                        camps.getOrDefault(GameAPI.getProfileHandler().getProfile(player).getCamp(), 0) + 1);
            }
        }

        // if there's more than 1 camp, nobody is currently winning
        if (camps.size() != 1)
            return;

        Camp winners = null;
        for (Camp camp1 : camps.keySet()) {
            winners = camp1;
            break;
        }

        // if there's no winner, nobody is currently winning
        if (winners == null)
            return;
        // if the camp is solo and there's more than 1 player in it, nobody is currently winning
        if (winners.isSolo() && camps.get(winners) > 1)
            return;

        // set the won variable to true so that the game won't be able to be won again
        this.setWon(true);

        List<GameProfile> validProfiles = GameAPI.getProfileHandler().getProfiles().stream()
                .filter(profile -> profile.getRole() != null && profile.getCamp() != null)
                .collect(Collectors.toList());

        Map<Camp, String> campText = new HashMap<>();
        for (Camp camp : GameAPI.getModuleHandler().getCurrentModule().getCamps()) {
            campText.put(camp, "\n §7• " + camp.getColor() + ChatColor.BOLD + camp.getName() + " §7:");
        }

        for (GameProfile profile : validProfiles) {
            if (profile.getCamp() == null) {
                continue;
            }

            String text = campText.get(profile.getCamp());
            text += "\n" + "  §8» " + profile.getCamp().getDarkColor() + (profile.isAlive() ? "" : "§m") + profile.getName() +
                    "§r §8[§c" + profile.getKills() + "§8] §8: " + profile.getCamp().getColor() + profile.getRole().getName();

            campText.put(profile.getCamp(), text);
        }

        Bukkit.broadcastMessage("§8§m+----------------------------------------+");
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(CC.prefix("§fVictoire des " + winners.getColor() + ChatColor.BOLD + winners.getName()));

        for (Camp camp : GameAPI.getModuleHandler().getCurrentModule().getCamps()) {
            if (campText.get(camp).isEmpty()) {
                continue;
            }

            Bukkit.broadcastMessage(campText.get(camp));
        }

        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("§8§m+----------------------------------------+");

        for (Player player : Bukkit.getOnlinePlayers()) {
            spawnFireworks(player.getLocation(), 5);

            Title.sendTitle(player, 10, 100, 10, "§6§lFIN DE PARTIE", "§fVictoire du camp des " + winners.getColor() + winners.getName() +
                    " §8(§a" + gameHandler.getPlayers().size() + "§8/§a" + validProfiles.size() + "§8)");
        }

        GameAPI.getModuleHandler().getCurrentModule().onEnd(System.currentTimeMillis() - gameHandler.getStartTime());

        /**
         * TODO: supprimer le code quand le système de fin de partie sera terminé
         */

        Bukkit.broadcastMessage(CC.prefix("Votre partie est §aterminée§f, votre serveur se fermera dans §a3 minutes§f."));

        API.getExecutorService().execute(StopCommand::uploadLogs);

        Bukkit.getScheduler().runTaskLater(GameAPI.getPlugin(), () -> {
            Bukkit.getOnlinePlayers().forEach(target -> target.kickPlayer("§cArrêt du serveur..."));
            ServerHandler serverHandler = API.getServerHandler();
            serverHandler.setStopped(true);
            serverHandler.removeServer(Bukkit.getPort());
            Bukkit.shutdown();
        }, 20 * 60 * 3);
    }

    @Override
    public void spawnFireworks(Location location, int amount) {
        Firework fw = (Firework) location.getWorld().spawnEntity(location, EntityType.FIREWORK);
        FireworkMeta fwm = fw.getFireworkMeta();

        fwm.setPower(2);
        fwm.addEffect(FireworkEffect.builder().withColor(Color.LIME).flicker(true).build());

        fw.setFireworkMeta(fwm);
        fw.detonate();

        for (int i = 0; i < amount; i++) {
            Location newLocation = location.add(new Vector(RANDOM.nextDouble() - 0.5, 0, RANDOM.nextDouble() - 0.5).multiply(5));
            Firework fw2 = (Firework) location.getWorld().spawnEntity(newLocation, EntityType.FIREWORK);
            fw2.setFireworkMeta(fwm);
        }
    }
}
