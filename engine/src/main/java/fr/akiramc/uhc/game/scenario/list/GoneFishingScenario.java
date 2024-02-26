package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.scenario.configuration.number.NumberConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.number.NumberConfigurationType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class GoneFishingScenario extends WrappedScenario {
    public GoneFishingScenario(GameEngine gameEngine) {
        super(gameEngine, new LureConfiguration(gameEngine));
    }

    @Override
    public String getName() {
        return "Gone Fishing";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7Au démarrage de la partie, §ctous",
                "§cles joueurs §7reçoivent une §ecanne",
                "§eà pêche §7avec §eLuck of the Sea §6255§7."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.FISHING_ROD);
    }

    @Override
    public ScenarioType getCategory() {
        return ScenarioType.GAMEPLAY;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @Override
    public void onGameStart() {
        ItemBuilder builder = new ItemBuilder(Material.FISHING_ROD);
        builder.addEnchant(Enchantment.LUCK, 255);

        int lureValue = this.getConfiguration(LureConfiguration.class).getValue();
        if (lureValue > 0) {
            builder.addEnchant(Enchantment.LURE, lureValue);
        }

        for (UUID uuid : gameEngine.getGameHandler().getPlayers()) {
            Player player = Bukkit.getPlayer(uuid);

            if (player != null) {
                player.getInventory().addItem(builder.toItemStack());
            }
        }
    }

    private static class LureConfiguration extends NumberConfiguration {
        public LureConfiguration(GameEngine gameEngine) {
            super(gameEngine, 3, " §8(§7Niveau§8)");
        }

        @Override
        public String getName() {
            return "Lure";
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.ENCHANTED_BOOK);
        }

        @Override
        public List<String> getDescription() {
            return Arrays.asList(
                    "§7Permet d'ajouter l'enchantement",
                    "§eLure §7aux §ecannes à pêches",
                    "§7que les joueurs reçoivent."
            );
        }

        @Override
        public int minValue() {
            return 0;
        }

        @Override
        public int maxValue() {
            return 5;
        }

        @Override
        public NumberConfigurationType getType() {
            return NumberConfigurationType.NORMAL;
        }
    }
}
