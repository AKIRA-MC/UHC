package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.scenario.configuration.number.NumberConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.number.NumberConfigurationType;
import fr.akiramc.uhc.game.scenario.configuration.timer.TimerConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.timer.TimerConfigurationType;
import fr.akiramc.uhc.util.nms.ItemMetadata;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class SkyHighScenario extends WrappedScenario {
    public SkyHighScenario(GameEngine gameEngine) {
        super(gameEngine, new YHighConfiguration(gameEngine), new ActivationTimerConfiguration(gameEngine), new DamageConfiguration(gameEngine));
    }

    @Override
    public String getName() {
        return "SkyHigh";
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7Les joueurs ne peuvent pas rester",
                "§7en dessous d'une §ccouche §7à",
                "§7partir d'un §ccertain temps§7."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.DIRT);
    }

    @Override
    public ScenarioType getCategory() {
        return ScenarioType.GAMEPLAY;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (event.getBlock().getType() == Material.DIRT) {
            ItemStack itemStack = event.getItemInHand();
            if (itemStack == null) {
                event.getPlayer().setItemInHand(new ItemStack(Material.DIRT));
            } else {
                itemStack.setAmount(1);
                event.getPlayer().setItemInHand(itemStack);
            }
        }
    }

    @Override
    public void onGameStart() {
        int timer = this.getConfiguration(ActivationTimerConfiguration.class).getValue();
        int y = this.getConfiguration(YHighConfiguration.class).getValue();
        int damage = this.getConfiguration(DamageConfiguration.class).getValue();

        for (UUID uuid : gameEngine.getGameHandler().getPlayers()) {
            Player player = Bukkit.getPlayer(uuid);

            if (player != null) {
                ItemStack itemStack = new ItemStack(Material.DIRT);
                ItemMetadata.setMetadata(itemStack, "sky_high", true);
                player.getInventory().addItem(itemStack);
            }
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                Bukkit.broadcastMessage(" ");
                Bukkit.broadcastMessage(CC.prefix("Le scenério §cSkyHigh §fa été §aactivé§f.", CC.UHC_PREFIX));
                Bukkit.broadcastMessage(CC.prefix("Rends-toi à la couche §c" + y + "§f si tu ne veux pas prendre §c" + damage +
                        "§4❤ §fde dégâts toutes les 60 secondes.", CC.UHC_PREFIX));
                Bukkit.broadcastMessage(" ");

                startDamageTask();
            }
        }.runTaskLater(gameEngine, timer * 20L);
    }

    private void startDamageTask() {
        int y = this.getConfiguration(YHighConfiguration.class).getValue();
        int damage = this.getConfiguration(DamageConfiguration.class).getValue();

        new BukkitRunnable() {
            @Override
            public void run() {
                for (UUID uuid : gameEngine.getGameHandler().getPlayers()) {
                    Player player = Bukkit.getPlayer(uuid);

                    if (player == null || player.getLocation().getY() > y) {
                        continue;
                    }

                    gameEngine.getProfileHandler().getProfile(player).removeHealth(damage * 2);
                    player.sendMessage(CC.prefix("Tu as pris §c" + damage + "§4❤ §fde dégâts car tu es en dessous " +
                            "de la couche §c" + y + "§f.", CC.UHC_PREFIX));
                }
            }
        }.runTaskTimer(gameEngine, 0, 20 * 60);
    }

    private static class YHighConfiguration extends NumberConfiguration {
        public YHighConfiguration(GameEngine gameEngine) {
            super(gameEngine, 200, "y");
        }

        @Override
        public String getName() {
            return "Couche";
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.DIRT);
        }

        @Override
        public List<String> getDescription() {
            return Arrays.asList(
                    "§7La couche à partir de laquelle",
                    "§7les joueurs prendront des",
                    "§cdégâts§7."
            );
        }

        @Override
        public int minValue() {
            return 150;
        }

        @Override
        public int maxValue() {
            return 225;
        }

        @Override
        public NumberConfigurationType getType() {
            return NumberConfigurationType.LOT;
        }
    }

    private static class ActivationTimerConfiguration extends TimerConfiguration {
        public ActivationTimerConfiguration(GameEngine gameEngine) {
            super(gameEngine, 10 * 60);
        }

        @Override
        public String getName() {
            return "Activation";
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.WATCH);
        }

        @Override
        public List<String> getDescription() {
            return Arrays.asList(
                    "§7Le temps avant que les",
                    "§7joueurs commencent à prendre",
                    "§7des §cdégâts§7."
            );
        }

        @Override
        public int minValue() {
            return 60;
        }

        @Override
        public int maxValue() {
            return 30 * 60;
        }

        @Override
        public TimerConfigurationType getType() {
            return TimerConfigurationType.NORMAL;
        }
    }

    private static class DamageConfiguration extends NumberConfiguration {
        public DamageConfiguration(GameEngine gameEngine) {
            super(gameEngine, 3, "§4❤");
        }

        @Override
        public ChatColor getColor() {
            return ChatColor.RED;
        }

        @Override
        public String getName() {
            return "Dégâts";
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.DIAMOND_SWORD);
        }

        @Override
        public List<String> getDescription() {
            return Arrays.asList(
                    "§7Les dégâts que les joueurs",
                    "§7prendront toutes les §cminutes§7."
            );
        }

        @Override
        public int minValue() {
            return 1;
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
