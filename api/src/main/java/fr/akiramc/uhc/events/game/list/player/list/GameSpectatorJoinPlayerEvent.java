package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class GameSpectatorJoinPlayerEvent extends GamePlayerEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    private Result result = Result.ALLOW;
    private String resultMessage;

    public GameSpectatorJoinPlayerEvent(Player player, GameProfile gameProfile) {
        super(player, gameProfile);
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public Result getResult() {
        return result;
    }

    public void setResult(Result result) {
        this.result = result;
    }

    public String getResultMessage() {
        return resultMessage;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public enum Result {
        ALLOW,
        KICK
    }
}
