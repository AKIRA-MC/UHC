package fr.akiramc.uhc.npc;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.npc.listener.NPCListener;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class EngineAttackNPCHandler implements AttackNPCHandler {
    private final GameEngine gameEngine;
    private final Map<UUID, EngineAttackNPC> npcs = new HashMap<>();

    public EngineAttackNPCHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        PluginManager pluginManager = gameEngine.getServer().getPluginManager();
        pluginManager.registerEvents(new NPCListener(this), this.gameEngine);
    }

    public EngineAttackNPC create(String name, String skinName) {
        EngineAttackNPC engineAttackNPC = new EngineAttackNPC(this, name, skinName);
        this.npcs.put(engineAttackNPC.getId(), engineAttackNPC);

        return engineAttackNPC;
    }

    public void delete(UUID uuid) {
        EngineAttackNPC npc = this.npcs.get(uuid);
        if (npc != null) {
            npc.destroy();
            this.npcs.remove(npc.getId());
        }
    }

    public void clear() {
        for (EngineAttackNPC npc : this.npcs.values()) {
            npc.destroy();
        }

        this.npcs.clear();
    }
}
