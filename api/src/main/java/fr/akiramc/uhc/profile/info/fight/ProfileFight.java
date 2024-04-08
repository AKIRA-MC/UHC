package fr.akiramc.uhc.profile.info.fight;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public interface ProfileFight {
    Collection<UUID> getFighters();

    void addFighter(UUID uuid);

    void removeFighter(UUID uuid);

    void startFight(Player player, Player fighter, long time);

    void startFight(Player player, Player fighter);

    void onFight(Player player, Player fighter);

    void endFight();

    long getTime();

    void setTime(long time);

    boolean isFighting();
}
