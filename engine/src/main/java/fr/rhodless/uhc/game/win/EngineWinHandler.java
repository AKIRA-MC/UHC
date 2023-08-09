package fr.rhodless.uhc.game.win;

import fr.rhodless.shared.util.TimeUtil;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.GameHandler;
import fr.rhodless.uhc.module.camp.Camp;
import fr.rhodless.uhc.module.role.Role;
import fr.rhodless.uhc.module.win.WinHandler;
import fr.rhodless.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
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

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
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

            String text = campHoverText.containsKey(profile.getCamp())
                    ? campHoverText.get(profile.getCamp())
                    : " §6§l┃§e §lUHC§7 » §f" + profile.getCamp().getName() + "\n ";
            text += "\n" + " §f▪ " + profile.getCamp().getDarkColor() + (profile.isAlive() ? "" : "§m") + profile.getName() + "§r §8[§c" + profile.getKills() + "§8] §8» " + profile.getCamp().getColor() + profile.getRole().getName();

            campHoverText.put(profile.getCamp(), text);
        }

        Bukkit.broadcastMessage("   ");
        Bukkit.broadcastMessage(" §6§l┃§e §lUHC§7 » §fFin de la partie");
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(" §e▪ §fInformations");
        Bukkit.broadcastMessage("    §8§l┃ §7Camp : §fVictoire du camp " + winners.getColor() + winners.getName());
        Bukkit.broadcastMessage("    §8§l┃ §7Durée : §a" + TimeUtil.niceTimeOM(GameAPI.getGameHandler().getDuration()));
        Bukkit.broadcastMessage("    §8§l┃ §7Joueurs    : §a" + GameAPI.getGameHandler().getPlayers().size() + " §fsur §a" + validProfiles.size());
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(" §e▪ §fCamps");
        campHoverText.forEach((camp, text) -> {
            TextComponent hoverComponent = new TextComponent(camp.getColor() + camp.getName());
            hoverComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{new TextComponent(text)}));

            TextComponent prefix = new TextComponent("    §8§l┃ §7");
            TextComponent hoverNotice = new TextComponent(" §8(§e« §fSurvole§8)");

            Bukkit.getOnlinePlayers().forEach(player -> player.spigot().sendMessage(prefix, hoverComponent, hoverNotice));
        });
        Bukkit.broadcastMessage(" ");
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
