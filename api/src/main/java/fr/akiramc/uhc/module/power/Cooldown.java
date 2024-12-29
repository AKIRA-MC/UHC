package fr.akiramc.uhc.module.power;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.events.game.list.player.list.GameCooldownDecreaseEvent;
import fr.akiramc.uhc.events.game.list.player.list.GameCooldownStartEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class Cooldown {
    private GameProfile profile;

    private final Consumer<Player> consumer;
    private final String name;
    private BukkitTask runnable;
    private int seconds;

    public Cooldown(GameProfile profile, String name, @Nullable Consumer<Player> consumer) {
        this.name = name;
        this.consumer = consumer;
        this.profile = profile;
    }

    public void start() {
        this.start(null);
    }

    public void start(@Nullable Player player) {
        if (runnable != null)
            runnable.cancel();

        GameCooldownStartEvent event = new GameCooldownStartEvent(player, profile, this);
        GameAPI.getPlugin().getServer().getPluginManager().callEvent(event);

        runnable = new BukkitRunnable() {
            @Override
            public void run() {
                if (seconds > 0) {
                    onSecond();
                    return;
                }
                cancel();

                if (player == null)
                    return;

                onEnd(player);
            }
        }.runTaskTimer(GameAPI.getPlugin(), 0, 20);
    }

    public void setProfile(GameProfile profile) {
        this.profile = profile;
    }

    public void onSecond() {
        GameCooldownDecreaseEvent event = new GameCooldownDecreaseEvent(profile.getPlayer(), profile, this);
        GameAPI.getPlugin().getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }

        this.seconds--;
    }

    public String getCooldownMessage() {
        return CC.prefix("§cCette capacité est encore en cooldown§8: §4" + TimeUtil.niceTime(this.getCooldown() * 1000L) + "§c.", CC.GAME_PREFIX);
    }

    public boolean hasCooldown(Player player) {
        if (this.getCooldown() <= 0) {
            return false;
        }

        player.sendMessage(getCooldownMessage());

        return true;
    }

    public boolean hasCooldown() {
        return this.getCooldown() > 0;
    }

    public void onEnd(Player player) {
        if (this.consumer != null) {
            this.consumer.accept(player);
        }
    }

    public void setCooldown(int seconds) {
        this.seconds = seconds;
    }

    public int getCooldown() {
        return seconds;
    }

    public String getName() {
        return name;
    }
}

