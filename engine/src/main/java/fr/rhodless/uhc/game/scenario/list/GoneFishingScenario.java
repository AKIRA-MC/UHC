package fr.rhodless.uhc.game.scenario.list;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.game.scenario.ScenarioType;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.game.scenario.configuration.number.NumberConfiguration;
import fr.rhodless.uhc.game.scenario.configuration.number.NumberConfigurationType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;


public class GoneFishingScenario extends Scenario {
    public GoneFishingScenario() {
        super(new LureConfiguration());
    }

    @Override
    public String getName() {
        return "Gone Fishing";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§fAu démarrage de la partie, §ctous les joueurs",
                "§freçoivent une §ecanne à pêche §favec §eLuck of",
                "§ethe Sea §6255§f."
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

        for (UUID uuid : GameAPI.getGameHandler().getPlayers()) {
            Player player = Bukkit.getPlayer(uuid);

            if (player != null) {
                player.getInventory().addItem(builder.toItemStack());
            }
        }
    }

    private static class LureConfiguration extends NumberConfiguration {
        public LureConfiguration() {
            super(3, " §8(§7Niveau§8)");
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
                    "§fPermet d'ajouter l'enchantement §eLure §faux",
                    "§ecannes à pêches §fque les joueurs reçoivent."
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
