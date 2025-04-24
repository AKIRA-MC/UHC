package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class NoFallScenario extends WrappedScenario {
    public NoFallScenario(GameEngine gameEngine) {
        super(gameEngine);
    }

    @Override
    public String getName() {
        return "NoFall";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§cDésactive §7les dégâts de chute."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.CHAINMAIL_BOOTS);
    }

    @Override
    public ScenarioType getCategory() {
        return EngineScenarioType.GAMEPLAY;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @EventHandler
    public void onFall(EntityDamageEvent event) {
        if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            event.setCancelled(true);
        }
    }
}
