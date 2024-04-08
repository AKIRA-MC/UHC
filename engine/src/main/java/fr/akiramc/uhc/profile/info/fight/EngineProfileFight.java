package fr.akiramc.uhc.profile.info.fight;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

import java.util.*;

@Getter
@Setter
public class EngineProfileFight implements ProfileFight {
    private final GameEngine gameEngine;
    private final GameProfile gameProfile;

    private final List<UUID> fighters = new ArrayList<>();
    private long time = -1;

    public EngineProfileFight(GameEngine gameEngine, GameProfile gameProfile) {
        this.gameEngine = gameEngine;
        this.gameProfile = gameProfile;
    }

    @Override
    public Collection<UUID> getFighters() {
        return Collections.unmodifiableCollection(fighters);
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
