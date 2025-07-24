package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class BowlessScenario extends WrappedScenario {
    public BowlessScenario(GameEngine gameEngine) {
        super(gameEngine);
    }

    @Override
    public String getName() {
        return "Bowless";
    }

    @Override
    public List<String> getDescription() {
        return List.of(
                "§7Les arcs sont §cdésactivés§7.",
                "§7Vous ne pouvez pas en obtenir.",
                "§7Vous ne pouvez pas en utiliser."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(org.bukkit.Material.BOW);
    }

    @Override
    public ScenarioType getCategory() {
        return EngineScenarioType.COMBAT;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @EventHandler
    public void onBowCraft(org.bukkit.event.inventory.PrepareItemCraftEvent event) {
        if (event.getRecipe() == null || event.getRecipe().getResult().getType() != org.bukkit.Material.BOW) {
            return;
        }
        event.getInventory().setResult(new ItemStack(org.bukkit.Material.AIR));
        event.getView().getPlayer().sendMessage("§cLes arcs sont désactivés dans cette partie.");
    }

    @EventHandler
    public void onBowUse(org.bukkit.event.player.PlayerInteractEvent event) {
        if (event.getItem() == null || event.getItem().getType() != org.bukkit.Material.BOW) {
            return;
        }
        event.setCancelled(true);
        event.getPlayer().getInventory().setItemInHand(new ItemStack(Material.AIR));
        event.getPlayer().sendMessage("§cLes arcs sont désactivés dans cette partie.");
        event.getPlayer().updateInventory();
    }
}