package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.ClickPlayerPower;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

public class GamePowerOnTargetEvent extends GamePlayerEvent implements Cancellable {
    public static final HandlerList HANDLERS = new HandlerList();

    private final Power power;

    private final GameProfile targetProfile;
    private final Player target;

    private boolean cancelled;

    public GamePowerOnTargetEvent(Player player, GameProfile gameProfile, Power power, GameProfile targetProfile, Player target) {
        super(player, gameProfile);
        this.power = power;
        this.targetProfile = targetProfile;
        this.target = target;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public Power getPower() {
        return power;
    }

    public GameProfile getTargetProfile() {
        return targetProfile;
    }

    public Player getTarget() {
        return target;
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
