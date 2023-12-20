package fr.akiramc.uhc.profile.info.fight;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class EngineGameProfileFight implements GameProfileFight {

    private final Set<UUID> fighters = new HashSet<>();
    private long time = -1;

    @Override
    public Set<UUID> getFighters() {
        return Collections.unmodifiableSet(fighters);
    }

    @Override
    public void addFighter(UUID uuid) {

        if (this.fighters.contains(uuid)) {
            return;
        }

        fighters.add(uuid);
    }

    @Override
    public void removeFighter(UUID uuid) {

        if (!this.fighters.contains(uuid)) {
            return;
        }

        fighters.remove(uuid);
    }

    @Override
    public void startFight(Player player, Player fighter, long time) {
        this.time = time;
        this.fighters.add(fighter.getUniqueId());
    }

    @Override
    public void startFight(Player player, Player fighter) {
        startFight(player, fighter, 15);
    }

    @Override
    public void onFight(Player player, Player fighter) {
        this.time = 15;
    }

    @Override
    public void endFight() {
        this.time = -1;
        this.fighters.clear();
    }

    @Override
    public boolean isFighting() {
        return this.time > 0;
    }
}
