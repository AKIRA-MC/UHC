package fr.akiramc.uhc.game.win;

import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.module.win.WinHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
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
    private final SecureRandom RANDOM = new SecureRandom();
    private final GameHandler gameHandler;

    private boolean won = false;

    public EngineWinHandler(GameHandler gameHandler) {
        this.gameHandler = gameHandler;
    }

    @Override
    public void attemptWin() {
        if (isWon()) return;

        // define all the numbers in the camp
        HashMap<Camp, Integer> camps = new HashMap<>();
        for (UUID uuid : gameHandler.getPlayers()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) continue;

            Role role = GameAPI.getProfileHandler().getProfile(player).getRole();
            if (role != null && GameAPI.getProfileHandler().getProfile(player).getCamp() != null) {
                camps.put(GameAPI.getProfileHandler().getProfile(player).getCamp(), camps.getOrDefault(GameAPI.getProfileHandler().getProfile(player).getCamp(), 0) + 1);
            }
        }

        // if there's more than 1 camp, nobody is currently winning
        if (camps.size() != 1) return;

        Camp winners = null;
        for (Camp camp1 : camps.keySet()) {
            winners = camp1;
            break;
        }

        // if there's no winner, nobody is currently winning
        if (winners == null) return;
        // if the camp is solo and there's more than 1 player in it, nobody is currently winning
        if (winners.isSolo() && camps.get(winners) > 1) return;

        // set the won variable to true so that the game won't be able to be won again
        this.setWon(true);

        List<GameProfile> validProfiles = GameAPI.getProfileHandler().getProfiles().stream()
                .filter(profile -> profile.getRole() != null && profile.getCamp() != null)
                .collect(Collectors.toList());

        Map<Camp, String> campHoverText = new HashMap<>();
        for (GameProfile profile : validProfiles) {
            if (profile.getCamp() == null) {
                continue;
            }

            String text = campHoverText.getOrDefault(profile.getCamp(), "");
            text += "\n" + " §8» " + profile.getCamp().getDarkColor() + (profile.isAlive() ? "" : "§m") + profile.getName() + "§r §8[§c" + profile.getKills() + "§8] §8: " + profile.getCamp().getColor() + profile.getRole().getName();

            campHoverText.put(profile.getCamp(), text);
        }

        Bukkit.broadcastMessage(" §7§m+----------------------------------------+");
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(" §6§l┃§e §fVictoire des " + winners.getColor() + ChatColor.BOLD + winners.getName());
        Bukkit.broadcastMessage(" ");
        campHoverText.forEach((camp, text) -> Bukkit.broadcastMessage(text));
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(" §7§m+----------------------------------------+");

        Bukkit.getOnlinePlayers().forEach(player -> spawnFireworks(player.getLocation(), 5));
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
