package fr.akiramc.uhc.profile.info.death;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.GameDeathPlayerEvent;
import fr.akiramc.uhc.events.game.list.player.list.GameRespawnPlayerEvent;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.utils.GlobalUtils;
import fr.akiramc.uhc.utils.Random;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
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
    private final Player killer;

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

                stack.removeIf(itemStack -> itemStack != null && itemStack.isSimilar(itemPower.getItemStack()));
            }
        }
        return stack;
    }

    public static void dropStuff(ItemStack[] inventory, ItemStack[] armor, Location location) {
        for (ItemStack content : inventory) {
            if (content == null || content.getType() == Material.AIR)
                continue;
            location.getWorld().dropItemNaturally(location, content);
        }
        for (ItemStack content : armor) {
            if (content == null || content.getType() == Material.AIR)
                continue;
            location.getWorld().dropItemNaturally(location, content);
        }
    }

    public void start() {
        Player player = getProfile().getPlayer();

        if (player == null) {
            end();
            return;
        }

        player.teleport(gameEngine.getGameHandler().getLobbyLocation());
        player.sendMessage(CC.error("Vous êtes mort. Il reste 10 secondes avant que votre mort soit définitive."));

        new BukkitRunnable() {
            @Override
            public void run() {
                if (respawned || ended) {
                    return;
                }

                if (Timers.PVP.isLoading() && profile.getRole() == null) {
                    respawn(null);
                    Bukkit.broadcastMessage(CC.prefix("§a" + player.getName() + " §fa été ressuscité§e automatiquement§f."));
                    return;
                }
                end();
            }
        }.runTaskLater(gameEngine, 10 * 20);
    }

    public void respawn(@Nullable Location nullableLocation) {
        if (nullableLocation == null) {
            int size = (int) gameEngine.getWorldHandler().getGameWorld().getWorldBorder().getSize();
            int x = (int) (Random.RANDOM.nextDouble() * (size / 3));
            int z = (int) (Random.RANDOM.nextDouble() * (size / 3));

            Block block = gameEngine.getWorldHandler().getGameWorld().getBlockAt(x, 50, z);
            int y = GlobalUtils.getHighestBlockYAt(block);
            nullableLocation = new Location(gameEngine.getWorldHandler().getGameWorld(), x, y + 1, z);
        }

        Player player = getProfile().getPlayer();
        if (player == null) {
            end();
            return;
        }

        Location finalToRespawn = nullableLocation;
        Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
            this.respawned = true;
            player.setHealth(player.getMaxHealth());
            player.teleport(finalToRespawn);
            profile.setDeathProcess(null);

            Bukkit.getPluginManager().callEvent(new GameRespawnPlayerEvent(this.profile.getPlayer(), this.profile, finalToRespawn));
        }, 10);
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
            dropStuff(inventory, armor, deathLocation);
        }

        this.profile.clearInventory();

        Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
            profile.setSpectator();

            Player player = this.profile.getPlayer();
            if (player != null) {
                player.teleport(this.getDeathLocation());
            }
        }, 2);
    }
}
