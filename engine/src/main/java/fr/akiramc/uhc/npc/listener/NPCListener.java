package fr.akiramc.uhc.npc.listener;

import fr.akiramc.uhc.npc.EngineNPCHandler;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.server.PluginDisableEvent;

import java.util.HashMap;
import java.util.UUID;

public class NPCListener implements Listener {
    private final EngineNPCHandler npcHandler;
    private final HashMap<UUID, Long> times = new HashMap<>();

    public NPCListener(EngineNPCHandler manager) {
        this.npcHandler = manager;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player) {
            UUID uuid = event.getDamager().getUniqueId();

            if (this.times.containsKey(uuid)) {
                long l = this.times.get(uuid);

                if (System.currentTimeMillis() - l < 490L) {
                    event.setCancelled(true);
                    return;
                }
            }

            if (this.npcHandler.getNpcs().containsKey(uuid)) {
                this.times.put(uuid, System.currentTimeMillis());
            }
        }
    }

    @EventHandler
    private void onPlayerDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (this.npcHandler.getNpcs().containsKey(entity.getUniqueId())) {
            this.npcHandler.delete(entity.getUniqueId());
        }
    }

    @EventHandler
    private void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (this.npcHandler.getNpcs().containsKey(player.getUniqueId())) {
            this.npcHandler.delete(player.getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onServerShutdown(PluginDisableEvent evt) {
        this.npcHandler.clear();
    }
}