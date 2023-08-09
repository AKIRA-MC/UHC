package fr.rhodless.uhc.nametag;

import org.bukkit.entity.Player;

public class BufferedEffectNameTag {
    private final Player otherPlayer;
    private final String text;

    public BufferedEffectNameTag(Player otherPlayer, String text) {
        this.otherPlayer = otherPlayer;
        this.text = text;
    }

    public Player getOtherPlayer() {
        return otherPlayer;
    }

    public String getText() {
        return text;
    }
}
