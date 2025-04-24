package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.scenario.configuration.list.number.NumberConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

@Getter
public class SafeMinersScenario extends WrappedScenario {
    public SafeMinersScenario(GameEngine gameEngine) {
        super(gameEngine, new YLevelConfiguration(40));
    }

    @Override
    public String getName() {
        return "SafeMiners";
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
                "§7En dessous d'une certaine couche,",
                "§7les joueurs ne prendront §caucun",
                "§cdégât de lave§7."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.LAVA_BUCKET);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getEntity();

        if (isLavaDamage(event.getCause()) && player.getLocation().getY() < this.getConfiguration(YLevelConfiguration.class).getValue()) {
            event.setCancelled(true);
        }
    }

    private boolean isLavaDamage(EntityDamageEvent.DamageCause cause) {
        return cause == EntityDamageEvent.DamageCause.LAVA
                || cause == EntityDamageEvent.DamageCause.FIRE
                || cause == EntityDamageEvent.DamageCause.FIRE_TICK;
    }

    @Getter
    @Setter
    private static class YLevelConfiguration extends NumberConfiguration {
        public YLevelConfiguration(int defaultValue) {
            super("Couche", "y", defaultValue);
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.LAVA_BUCKET);
        }

        @Override
        public List<String> getDescription() {
            return Arrays.asList(
                    "§7La couche à partir de laquelle",
                    "§7les joueurs ne prendront",
                    "§caucun dégât de lave§7."
            );
        }

        @Override
        public int minValue() {
            return 30;
        }

        @Override
        public int maxValue() {
            return 50;
        }

        @Override
        public NumberConfigurationType getType() {
            return NumberConfigurationType.NORMAL;
        }
    }
}