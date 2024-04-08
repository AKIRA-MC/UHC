package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.death.ProfileDeath;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class GamePreDeathPlayerEvent extends GamePlayerEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    private final ProfileDeath process;

    public GamePreDeathPlayerEvent(ProfileDeath process, Player player, GameProfile gameProfile) {
        super(player, gameProfile);
        this.process = process;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public ProfileDeath getProcess() {
        return process;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
