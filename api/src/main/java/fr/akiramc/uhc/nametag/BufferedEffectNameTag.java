package fr.akiramc.uhc.nametag;

import org.bukkit.entity.Player;

public class BufferedEffectNameTag {
    private final Player otherPlayer;
    private final String text;
    private final boolean ignoreSneaking;

    public BufferedEffectNameTag(Player otherPlayer, String text) {
        this.otherPlayer = otherPlayer;
        this.text = text;
        this.ignoreSneaking = false;
    }

    public BufferedEffectNameTag(Player otherPlayer, String text, boolean ignoreSneaking) {
        this.otherPlayer = otherPlayer;
        this.text = text;
        this.ignoreSneaking = ignoreSneaking;
    }

    public Player getOtherPlayer() {
        return otherPlayer;
    }

    public String getText() {
        return text;
    }

    public boolean isIgnoreSneaking() {
        return ignoreSneaking;
    }
}
