package fr.rhodless.uhc.game.scenario.list;

import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.game.scenario.ScenarioType;
import fr.rhodless.bukkit.util.chat.CC;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;


public class NoSwordScenario extends Scenario {
    @Override
    public String getName() {
        return "NoSword";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§fLes §aépées§f ne peuvent pas être craftées."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.DIAMOND_SWORD);
    }

    @Override
    public ScenarioType getCategory() {
        return ScenarioType.COMBAT;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        if (event.getRecipe().getResult().getType().name().contains("SWORD")) {
            event.setCancelled(true);
            event.getWhoClicked().sendMessage(CC.error("Vous ne pouvez pas craft d'épée."));
        }
    }
}
