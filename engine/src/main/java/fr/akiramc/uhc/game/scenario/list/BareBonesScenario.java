package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.GameDeathPlayerEvent;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.list.number.NumberConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class BareBonesScenario extends WrappedScenario {

    public BareBonesScenario(GameEngine gameEngine) {
        super(gameEngine, new DiamondConfiguration(), new GoldenAppleConfiguration(),
              new ArrowConfiguration(), new StringConfiguration()
        );
    }

    @Override
    public String getName() {
        return "BareBones";
    }

    @Override
    public List<String> getDescription() {
        return List.of(
            "§7Tous les minerais sauf le fer et le charbon",
                "§7laisseront tomber des §flingots de fer",
                "§7A leur §cmort§7, chaque joueur laisse tomber",
                "§7des §bdiamant§7, §epomme dorées§7, flèches et §fficelles",
                "§7Les §btables d'enchantement§7, les enclumes",
                "§7et §eles pommes dorées §7ne peuvent §cpas §7être craftées",
                "§7Le §cNether est désactivé."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.BONE);
    }

    @Override
    public ScenarioType getCategory() {
        return EngineScenarioType.COMBAT;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @Override
    public List<ScenarioConfiguration> getConfigurations() {
        return List.of(new DiamondConfiguration(), new GoldenAppleConfiguration(),
                       new ArrowConfiguration(), new StringConfiguration()
        );
    }

    @Override
    public void onPreStart() {
        var nether = gameEngine.getGameHandler().getGameConfiguration().getNether();
        nether.setNether(false);
        gameEngine.getGameHandler().getGameConfiguration().setNether(nether);
    }


    @EventHandler
    public void onPlayerDeath(GameDeathPlayerEvent event) {
        var process = event.getProcess();
        var inventory = new ItemStack[40];

        int x = 0;
        for (ItemStack stack : process.getInventory()) {
           inventory[x] = stack;
           x++;
        }

        int diamondCount = getConfiguration(DiamondConfiguration.class).getValue();
        if (diamondCount > 0) {
            inventory[36] = new ItemStack(Material.DIAMOND, diamondCount);
        }

        int goldenAppleCount = getConfiguration(GoldenAppleConfiguration.class).getValue();
        if (goldenAppleCount > 0) {
            inventory[37] = new ItemStack(Material.GOLDEN_APPLE, goldenAppleCount);
        }

        int arrowCount = getConfiguration(ArrowConfiguration.class).getValue();
        if (arrowCount > 0) {
            inventory[38] = new ItemStack(Material.ARROW, arrowCount);
        }

        int stringCount = getConfiguration(StringConfiguration.class).getValue();
        if (stringCount > 0) {
            inventory[39] = new ItemStack(Material.STRING, stringCount);
        }

        process.setInventory(inventory);
    }

    @Getter
    @Setter
    private static class DiamondConfiguration extends NumberConfiguration {
        public DiamondConfiguration() {
            super("Diamants", " diamants", 1);
        }

        @Override
        public int minValue() {
            return 0;
        }

        @Override
        public int maxValue() {
            return 64;
        }

        @Override
        public NumberConfigurationType getType() {
            return NumberConfigurationType.NORMAL;
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.DIAMOND);
        }

        @Override
        public List<String> getDescription() {
            return List.of(
                "§7Nombre de §bdiamants §7laissés",
                "§7par un joueur à sa §cmort§7."
            );
        }
    }

    @Getter
    @Setter
    private static class GoldenAppleConfiguration extends NumberConfiguration {
        public GoldenAppleConfiguration() {
            super("Pommes dorées", " pommes dorées", 0);
        }

        @Override
        public int minValue() {
            return 0;
        }

        @Override
        public int maxValue() {
            return 64;
        }

        @Override
        public NumberConfigurationType getType() {
            return NumberConfigurationType.NORMAL;
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.GOLDEN_APPLE);
        }

        @Override
        public List<String> getDescription() {
            return List.of(
                "§7Nombre de §epommes dorées §7laissées",
                "§7par un joueur à sa §cmort§7."
            );
        }
    }

    @Getter
    @Setter
    private static class ArrowConfiguration extends NumberConfiguration {
        public ArrowConfiguration() {
            super("Flèches", " flèches", 32);
        }

        @Override
        public int minValue() {
            return 0;
        }

        @Override
        public int maxValue() {
            return 128;
        }

        @Override
        public NumberConfigurationType getType() {
            return NumberConfigurationType.NORMAL;
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.ARROW);
        }

        @Override
        public List<String> getDescription() {
            return List.of(
                "§7Nombre de flèches laissées",
                "§7par un joueur à sa §cmort§7."
            );
        }
    }

    @Getter
    @Setter
    private static class StringConfiguration extends NumberConfiguration {
    public StringConfiguration() {
            super("Ficelles", " ficelles", 2);
        }

        @Override
        public int minValue() {
            return 0;
        }

        @Override
        public int maxValue() {
            return 128;
        }

        @Override
        public NumberConfigurationType getType() {
            return NumberConfigurationType.NORMAL;
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.STRING);
        }

        @Override
        public List<String> getDescription() {
            return List.of(
                "§7Nombre de §fficelles §7laissées",
                "§7par un joueur à sa §cmort§7."
            );
        }
    }
}
