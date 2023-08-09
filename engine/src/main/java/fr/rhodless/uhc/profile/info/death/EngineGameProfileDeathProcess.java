package fr.rhodless.uhc.profile.info.death;

import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.events.game.list.player.list.GameDeathPlayerEvent;
import fr.rhodless.uhc.events.game.list.player.list.GameRespawnPlayerEvent;
import fr.rhodless.uhc.game.timer.Timers;
import fr.rhodless.uhc.module.Module;
import fr.rhodless.uhc.module.power.Power;
import fr.rhodless.uhc.module.power.defaults.ItemPower;
import fr.rhodless.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import javax.annotation.Nullable;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
@Setter
public class EngineGameProfileDeathProcess implements GameProfileDeathProcess {
    private final SecureRandom RANDOM = new SecureRandom();

    private final GameProfile profile;
    private final Player killer;
    private final Location deathLocation;
    private ItemStack[] inventory;
    private ItemStack[] armor;

    private int announceAfter;
    private Consumer<GameProfile> endAction;

    private boolean respawned;

    public EngineGameProfileDeathProcess(GameProfile profile, Player killer, Location deathLocation, ItemStack[] inventory, ItemStack[] armor) {
        this.profile = profile;
        this.killer = killer;
        this.deathLocation = deathLocation;
        this.inventory = inventory;
        this.armor = armor;
    }

    public void start() {
        Player player = getProfile().getPlayer();

        if (player == null) {
            if (endAction != null) {
                endAction.accept(getProfile());
            }
            end();
            return;
        }

        player.teleport(GameAPI.getGameHandler().getLobbyLocation());
        player.sendMessage(CC.prefix("§fVous êtes §cmort §fmais avez une chance d'être §aressuscités§f."));
        player.sendMessage(CC.prefix("Ne vous déconnectez pas."));

        new BukkitRunnable() {
            @Override
            public void run() {
                if (respawned) {
                    if (endAction != null) {
                        endAction.accept(getProfile());
                    }
                    return;
                }

                if (Timers.PVP.isLoading()) {
                    respawn(null);
                    Bukkit.broadcastMessage(CC.prefix("§a" + player.getName() + " §fa été ressuscité§e automatiquement§f."));
                    return;
                }
                end();
            }
        }.runTaskLater(GameAPI.getPlugin(), 10 * 20);
    }

    public void respawn(@Nullable Location toRespawn) {
        if (toRespawn == null) {
            int x = (int) (RANDOM.nextDouble() * (GameAPI.getWorldHandler().getGameWorld().getWorldBorder().getSize() / 2));
            int z = (int) (RANDOM.nextDouble() * (GameAPI.getWorldHandler().getGameWorld().getWorldBorder().getSize() / 2));
            int y = GameAPI.getWorldHandler().getGameWorld().getHighestBlockYAt(x, z) + 1;
            toRespawn = new Location(GameAPI.getWorldHandler().getGameWorld(), x, y, z);
        }

        Player player = getProfile().getPlayer();
        if (player == null) {
            end();
            return;
        }

        Location finalToRespawn = toRespawn;
        Bukkit.getScheduler().runTaskLater(GameAPI.getPlugin(), () -> {
            this.respawned = true;
            player.teleport(finalToRespawn);
            player.setHealth(player.getMaxHealth());
            player.sendMessage(CC.prefix("§fVous avez été §aressuscité§f."));
            profile.setDeathProcess(null);

            Bukkit.getPluginManager().callEvent(new GameRespawnPlayerEvent(this.profile.getPlayer(), this.profile, finalToRespawn));
        }, 10);
    }

    public void end() {
        profile.setDeathProcess(null);

        Module module = GameAPI.getModuleHandler().getCurrentModule();
        try {
            Bukkit.getPluginManager().callEvent(new GameDeathPlayerEvent(this.deathLocation, this.profile.getPlayer(), this.profile, killer, false));
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.profile.handleDeath(killer);

        List<ItemStack> itemStackClone = new ArrayList<>(Arrays.asList(this.inventory));
        if (this.profile.getRole() != null && this.profile.getRole().getPowers() != null) {
            for (Power power : this.profile.getRole().getPowers()) {
                if (!(power instanceof ItemPower itemPower)) continue;

                itemStackClone.removeIf(itemStack -> itemStack != null && itemStack.isSimilar(itemPower.getItemStack()));
            }
        }
        inventory = itemStackClone.toArray(new ItemStack[0]);

        if (module.shouldDropDeathStuff()) {
            for (ItemStack content : this.inventory) {
                if (content == null || content.getType() == Material.AIR) continue;
                this.getDeathLocation().getWorld().dropItemNaturally(this.getDeathLocation(), content);
            }
            for (ItemStack content : this.armor) {
                if (content == null || content.getType() == Material.AIR) continue;
                this.getDeathLocation().getWorld().dropItemNaturally(this.getDeathLocation(), content);
            }
        }

        this.profile.clearInventory();

        Bukkit.getScheduler().runTaskLater(GameAPI.getPlugin(), () -> {
            profile.setSpectator();

            Player player = this.profile.getPlayer();
            if (player != null) {
                player.teleport(this.getDeathLocation());
            }
        }, 2);
    }
}
