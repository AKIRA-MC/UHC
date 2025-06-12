package fr.akiramc.uhc.effect.glow;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.module.glow.GlowModule;
import com.lunarclient.apollo.player.ApolloPlayer;
import com.lunarclient.apollo.player.ApolloPlayerManager;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.event.ServerTickEvent;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.power.defaults.ClickPlayerPower;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.utils.GlobalUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.potion.PotionEffectType;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class GlowEffectHandler implements Listener {
    private static final Map<ChatColor, Color> COLOR_MAPPINGS = new HashMap<>() {{
        put(ChatColor.BLACK, new Color(0, 0, 0));
        put(ChatColor.DARK_BLUE, new Color(0, 0, 170));
        put(ChatColor.DARK_GREEN, new Color(0, 170, 0));
        put(ChatColor.DARK_AQUA, new Color(0, 170, 170));
        put(ChatColor.DARK_RED, new Color(170, 0, 0));
        put(ChatColor.DARK_PURPLE, new Color(170, 0, 170));
        put(ChatColor.GOLD, new Color(255, 170, 0));
        put(ChatColor.GRAY, new Color(170, 170, 170));
        put(ChatColor.DARK_GRAY, new Color(85, 85, 85));
        put(ChatColor.BLUE, new Color(85, 85, 255));
        put(ChatColor.GREEN, new Color(85, 255, 85));
        put(ChatColor.AQUA, new Color(85, 255, 255));
        put(ChatColor.RED, new Color(255, 85, 85));
        put(ChatColor.LIGHT_PURPLE, new Color(255, 85, 255));
        put(ChatColor.YELLOW, new Color(255, 255, 85));
        put(ChatColor.WHITE, new Color(255, 255, 255));
    }};

    private final GameEngine gameEngine;

    private final Map<GameProfile, GameProfile> glowTargets = new HashMap<>();

    public GlowEffectHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        gameEngine.getServer().getPluginManager().registerEvents(this, gameEngine);
    }

    @EventHandler
    public void onTick(ServerTickEvent event) {
        BukkitAPI.getExecutorService().execute(this::tick);
    }

    private void tick() {
        ApolloPlayerManager playerManager = Apollo.getPlayerManager();
        GlowModule glowModule = Apollo.getModuleManager().getModule(GlowModule.class);
        for (Player player : Bukkit.getOnlinePlayers()) {
            GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
            Optional<ApolloPlayer> apolloPlayerOptional = player == null ? Optional.empty() : playerManager.getPlayer(player.getUniqueId());

            if (apolloPlayerOptional.isEmpty() || profile.getRole() == null || !profile.isAlive()) {
                glowTargets.remove(profile);
                continue;
            }

            ApolloPlayer apolloPlayer = apolloPlayerOptional.get();
            GameProfile targetProfile = glowTargets.get(profile);
            Player target = targetProfile == null ? null : targetProfile.getPlayer();
            ItemPower holdingPower = profile.getRole().getPowers().stream()
                    .filter(power -> power instanceof ItemPower)
                    .map(power -> (ItemPower) power)
                    .filter(power -> power instanceof ClickPlayerPower clickPlayerPower && clickPlayerPower.isAimingGlowEffect() || power.getPlayerGlowingDistance() != -1)
                    .filter(clickPlayerPower -> clickPlayerPower.isSimilar(player.getItemInHand()))
                    .findFirst().orElse(null);
            if (holdingPower == null) {
                if (targetProfile != null) {
                    glowModule.resetGlow(apolloPlayer, targetProfile.getDisplayUniqueId());
                }
                continue;
            }

            int maxDistance = holdingPower instanceof ClickPlayerPower clickPower ? clickPower.getDistance() : holdingPower.getPlayerGlowingDistance();
            Player lookingAt = GlobalUtils.getLookingPlayer(player, maxDistance);
            if (targetProfile != null) {
                if (target == null) {
                    glowTargets.remove(profile);
                    continue;
                }

                if (!target.equals(lookingAt)) {
                    glowModule.resetGlow(apolloPlayer, targetProfile.getDisplayUniqueId());
                    glowTargets.remove(profile);
                }
            }

            if (lookingAt == null || lookingAt.isSneaking() || lookingAt.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                continue;
            }

            GameProfile lookingAtProfile = gameEngine.getProfileHandler().getProfile(lookingAt);
            glowTargets.put(profile, lookingAtProfile);
            glowModule.overrideGlow(apolloPlayer, lookingAtProfile.getDisplayUniqueId(), COLOR_MAPPINGS.get(holdingPower.getColor()));
        }
    }
}
