package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.module.power.Cooldown;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

public class GameCooldownDecreaseEvent extends GamePlayerEvent implements Cancellable {
    public static final HandlerList HANDLERS = new HandlerList();

    private final Cooldown cooldown;

    private boolean cancelled;

    public GameCooldownDecreaseEvent(Player player, GameProfile gameProfile, Cooldown cooldown) {
        super(player, gameProfile);
        this.cooldown = cooldown;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public Cooldown getCooldown() {
        return cooldown;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
