package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class BookDisenchantScenario extends WrappedScenario {

    public BookDisenchantScenario(GameEngine gameEngine) {
        super(gameEngine);
    }

    @Override
    public String getName() {
        return "BookDisenchant";
    }

    @Override
    public List<String> getDescription() {
        return List.of(
            "§7Quand vous faites un clic gauche",
                "§7sur une table d'enchantement avec un livre enchanté,",
                "§7l'enchantement sera retiré du livre."
        );
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        var player = event.getPlayer();
        var item = event.getItem();

        if (item == null || item.getType() != Material.ENCHANTED_BOOK) return;
        if (event.getAction() != Action.LEFT_CLICK_BLOCK) return;
        if (event.getClickedBlock() == null || event.getClickedBlock().getType() != Material.ENCHANTMENT_TABLE) return;

        if (player.getItemInHand().getAmount() == 1) {
            player.setItemInHand(new ItemStack(Material.BOOK));
        } else {
            if (player.getInventory().firstEmpty() == -1) {
                player.sendMessage("§cVotre inventaire est plein.");
                return;
            }

            player.getItemInHand().setAmount(player.getItemInHand().getAmount() - 1);
            player.getInventory().addItem(new ItemStack(Material.BOOK));
        }
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.BOOK);
    }

    @Override
    public ScenarioType getCategory() {
        return EngineScenarioType.MINING;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }
}
