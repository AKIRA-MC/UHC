package fr.akiramc.uhc.profile.info.death;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.GameDeathPlayerEvent;
import fr.akiramc.uhc.events.game.list.player.list.GameRespawnPlayerEvent;
import fr.akiramc.uhc.game.scenario.list.MysteryTeamsScenario;
import fr.akiramc.uhc.game.scenario.list.TimeBombScenario;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.utils.Random;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitRunnable;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
@Setter
public class EngineProfileDeath implements ProfileDeath {
    private final GameEngine gameEngine;

    private final GameProfile profile;
    private Player killer;

    private Location deathLocation;
    private ItemStack[] inventory;
    private ItemStack[] armor;

    private boolean respawned = false;
    private boolean ended = false;

    public EngineProfileDeath(GameEngine gameEngine, GameProfile profile, Player killer, Location deathLocation,
                              ItemStack[] inventory, ItemStack[] armor) {
        this.gameEngine = gameEngine;
        this.profile = profile;
        this.killer = killer;
        this.deathLocation = deathLocation;
        this.inventory = inventory;
        this.armor = armor;
    }

    public static List<ItemStack> removePowers(Role role, List<ItemStack> stack) {
        if (role != null && role.getPowers() != null) {
            for (Power power : role.getPowers()) {
                if (!(power instanceof ItemPower itemPower))
                    continue;

                stack.removeIf(itemStack -> itemStack != null && itemPower.isSimilar(itemStack));
            }
        }
        return stack;
    }

    public static void dropStuff(GameEngine gameEngine, ItemStack[] inventory, ItemStack[] armor, Location location) {
        TimeBombScenario timeBombScenario = gameEngine.getGameHandler().getScenarioHandler().getEnabledScenario(TimeBombScenario.class);
        if (timeBombScenario != null) {
            boolean foundGoldenApple = false;
            for (ItemStack itemStack : inventory) {
                if (itemStack != null && itemStack.getType() == Material.GOLDEN_APPLE && itemStack.getAmount() < 64) {
                    itemStack.setAmount(itemStack.getAmount() + 1);
                    foundGoldenApple = true;
                    break;
                }
            }

            List<ItemStack> inventoryList = new ArrayList<>(Arrays.asList(inventory));
            if (!foundGoldenApple) {
                inventoryList.add(new ItemStack(Material.GOLDEN_APPLE));
            }

            timeBombScenario.handleDeath(inventoryList, new ArrayList<>(Arrays.asList(armor)), location);
            return;
        }

        MysteryTeamsScenario mysteryTeamsScenario = gameEngine.getGameHandler().getScenarioHandler().getEnabledScenario(MysteryTeamsScenario.class);

        for (ItemStack content : inventory) {
            if (content == null || content.getType() == Material.AIR)
                continue;

            if (mysteryTeamsScenario != null && content.getType() == Material.BANNER) {
                continue;
            }

            location.getWorld().dropItemNaturally(location, content);
        }
        for (ItemStack content : armor) {
            if (content == null || content.getType() == Material.AIR)
                continue;
            location.getWorld().dropItemNaturally(location, content);
        }

        location.getWorld().dropItemNaturally(location, new ItemStack(Material.GOLDEN_APPLE));
    }

    public void start() {
        Player player = getProfile().getPlayer();

        if (player == null) {
            end();
            return;
        }

        player.teleport(gameEngine.getGameHandler().getLobbyLocation());
        player.sendMessage(CC.prefix("§cTu es mort. Ta mort sera définitive dans 10 secondes, ne te déconnecte pas.", CC.GAME_PREFIX));

        new BukkitRunnable() {
            @Override
            public void run() {
                if (respawned || ended) {
                    return;
                }

                if (Timers.PVP.isLoading() && profile.getRole() == null) {
                    respawn(null);
                    Bukkit.broadcastMessage(CC.prefix("§a" + player.getName() + " §fa été ressuscité§b automatiquement§f.", CC.GAME_PREFIX));
                    return;
                }
                end();
            }
        }.runTaskLater(gameEngine, 10 * 20);
    }

    public void respawn(@Nullable Location nullableLocation) {
        if (nullableLocation == null) {
            World world = gameEngine.getWorldHandler().getGameWorld();
            int size = (int) world.getWorldBorder().getSize();
            int x = (int) (Random.RANDOM.nextDouble() * ((double) size / 3));
            int z = (int) (Random.RANDOM.nextDouble() * ((double) size / 3));

            Block block = world.getBlockAt(x, 50, z);
            int y = world.getHighestBlockYAt(block.getLocation());
            nullableLocation = new Location(world, x, y + 1, z);
        }

        Player player = getProfile().getPlayer();
        if (player == null) {
            end();
            return;
        }

        Location finalToRespawn = nullableLocation;
        this.respawned = true;
        player.setHealth(player.getMaxHealth());
        player.teleport(finalToRespawn);

        player.setLevel(profile.getLevel());
        player.setExp(profile.getExperience());
        player.setTotalExperience(profile.getTotalExperience());

        profile.setDeathProcess(null);

        Bukkit.getPluginManager().callEvent(new GameRespawnPlayerEvent(this.profile.getPlayer(), this.profile, finalToRespawn));
    }

    public void end() {
        profile.setDeathProcess(null);
        this.ended = true;

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        try {
            Bukkit.getPluginManager().callEvent(new GameDeathPlayerEvent(this, this.deathLocation,
                    this.profile.getPlayer(), this.profile, killer, false));
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.profile.handleDeath(killer);

        inventory = removePowers(profile.getRole(), new ArrayList<>(Arrays.asList(this.inventory))).toArray(new ItemStack[0]);
        if (module.isDropStuff()) {
            dropStuff(gameEngine, inventory, armor, deathLocation);

            if (killer != null) {
                killer.setLevel(killer.getLevel() + 8);
            }
        }

        this.profile.clearInventory();

        if (!module.isWaitBeforeDeath()) {
            Player player = this.profile.getPlayer();
            if (player != null) {
                player.spigot().respawn();
                profile.setSpectator();

                if (!gameEngine.getGameHandler().getGameConfiguration().isSpectator()) {
                    Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
                        player.sendMessage(CC.prefix("§7Retour au lobby dans 10 secondes !", CC.GAME_PREFIX));

                        Bukkit.getScheduler().runTaskLater(gameEngine, () -> player.kickPlayer("§7Retour au lobby..."), 10 * 20L);
                    }, 1);
                }
            }
            if (player != null) {
                PlayerInventory playerInventory = player.getInventory();
                int firstEmpty = playerInventory.firstEmpty();

                if (firstEmpty >= 0 && firstEmpty < 9) {
                    playerInventory.setHeldItemSlot(firstEmpty);
                }
                player.teleport(this.getDeathLocation());
            }
        } else {
            Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
                profile.setSpectator();

                Player player = this.profile.getPlayer();
                if (player != null) {
                    PlayerInventory playerInventory = player.getInventory();
                    int firstEmpty = playerInventory.firstEmpty();

                    if (firstEmpty >= 0 && firstEmpty < 9) {
                        playerInventory.setHeldItemSlot(firstEmpty);
                    }
                    player.teleport(this.getDeathLocation());
                }
            }, 2);
        }
    }
}
