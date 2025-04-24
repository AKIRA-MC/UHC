package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import org.bukkit.Material;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.List;

public class BetaZombieScenario extends WrappedScenario {
    public static SecureRandom RANDOM = new SecureRandom();
    private final ItemStack featherItem = new ItemStack(Material.FEATHER);

    public BetaZombieScenario(GameEngine gameEngine) {
        super(gameEngine);
    }

    @Override
    public String getName() {
        return "BetaZombies";
    }

    @Override
    public ScenarioType getCategory() {
        return EngineScenarioType.MINING;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7Les zombies relâchent des",
                "§7plumes à leur mort avec un",
                "§7taux de drop d'une chance",
                "§7sur §ctrois§7."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.ROTTEN_FLESH);
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent entityDeathEvent) {
        if (entityDeathEvent.getEntity() instanceof Zombie) {
            int p = RANDOM.nextInt(3);
            if (p == 1) {
                entityDeathEvent.getEntity().getWorld().dropItemNaturally(entityDeathEvent.getEntity().getLocation(), featherItem);
            }
        }
    }
}
