package fr.akiramc.uhc.world.football;

import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.server.football.FootballerWrapper;
import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.world.EngineWorldHandler;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

@Getter
public class GameFootballWrapper implements FootballerWrapper {
    private final GameEngine gameEngine;
    private final EngineWorldHandler worldHandler;

    private final World world;
    private final Cuboid redGoal;
    private final Cuboid blueGoal;

    private final Location cornerFieldA;
    private final Location cornerFieldB;

    private final Location centerLocation;
    private final Location statsLocation;

    public GameFootballWrapper(GameEngine gameEngine, EngineWorldHandler worldHandler) {
        this.gameEngine = gameEngine;
        this.worldHandler = worldHandler;

        this.world = worldHandler.getGameWorld();
        this.centerLocation = new Location(world, -50.5, 179, 11.5);
        this.statsLocation = new Location(world, -63.5, 179, 11.5, -90, 0);

        this.cornerFieldA = new Location(world, -38.5, 178, 31.5);
        this.cornerFieldB = new Location(world, -61.5, 200, -7.5);
        this.redGoal = new Cuboid(new Location(world, -46.5, 178, 30.5), new Location(world, -54.5, 184, 33.5));
        this.blueGoal = new Cuboid(new Location(world, -46.5, 178, -6.5), new Location(world, -54.5, 184, -10.5));
    }

    @Override
    public boolean isValid(Player player, BukkitPlayer bukkitPlayer) {
        return true;
    }

    @Override
    public void updateInventory(boolean inFootball, Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        profile.refreshHotbar();
    }
}
