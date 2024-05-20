package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.module.power.Cooldown;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class GameCooldownStartEvent extends GamePlayerEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    private final Cooldown cooldown;

    public GameCooldownStartEvent(Player player, GameProfile gameProfile, Cooldown cooldown) {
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
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
