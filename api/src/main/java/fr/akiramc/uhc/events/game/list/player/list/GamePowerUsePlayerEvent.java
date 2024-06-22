package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

public class GamePowerUsePlayerEvent extends GamePlayerEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    private final Power power;

    public GamePowerUsePlayerEvent(Player player, GameProfile gameProfile, Power power) {
        super(player, gameProfile);
        this.power = power;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public Power getPower() {
        return power;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
