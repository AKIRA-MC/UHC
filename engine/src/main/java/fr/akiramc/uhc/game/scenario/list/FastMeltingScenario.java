package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Furnace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.List;

public class FastMeltingScenario extends WrappedScenario {
    public FastMeltingScenario(GameEngine gameEngine) {
        super(gameEngine);
    }

    @Override
    public String getName() {
        return "FastMelting";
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
                "§7Tous les minerais cuisent",
                "§7plus rapidement"
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.FURNACE);
    }

    @EventHandler
    public void onBurn(FurnaceBurnEvent e) {
        Block b = e.getBlock();
        handleCookingTime((Furnace) e.getBlock().getState());
    }

    private void handleCookingTime(Furnace block) {
        new BukkitRunnable() {
            public void run() {
                if ((block.getCookTime() > 0) || (block.getBurnTime() > 0)) {
                    block.setCookTime((short) (block.getCookTime() + 4));
                    block.update();
                } else {
                    cancel();
                }
            }
        }.runTaskTimer(gameEngine, 1L, 1L);
    }
}
