package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class NoSwordScenario extends WrappedScenario {
    public NoSwordScenario(GameEngine gameEngine) {
        super(gameEngine);
    }

    @Override
    public String getName() {
        return "NoSword";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7Les §aépées§7 ne peuvent pas être",
                "§7craftées."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.DIAMOND_SWORD);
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
    public void onCraft(CraftItemEvent event) {
        if (event.getRecipe().getResult().getType().name().contains("SWORD")) {
            event.setCancelled(true);
            event.getWhoClicked().sendMessage(CC.prefix("§cTu peux pas craft d'épée !", CC.UHC_PREFIX));
        }
    }
}
