package fr.akiramc.uhc.npc;

import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.npc.listener.NPCListener;
import lombok.Getter;
import org.bukkit.plugin.PluginManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class EngineNPCHandler implements AttackNPCHandler {
    private final GameEngine gameEngine;
    private final Map<UUID, EngineNPC> npcs = new HashMap<>();

    public EngineNPCHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        PluginManager pluginManager = gameEngine.getServer().getPluginManager();
        pluginManager.registerEvents(new NPCListener(this), this.gameEngine);
    }

    public EngineNPC create(String name, Skin skin) {
        EngineNPC engineNPC = new EngineNPC(gameEngine, this, name, skin);
        this.npcs.put(engineNPC.getId(), engineNPC);

        return engineNPC;
    }

    public void delete(UUID uuid) {
        EngineNPC npc = this.npcs.get(uuid);
        if (npc != null) {
            npc.destroy();
            this.npcs.remove(npc.getId());
        }
    }

    public void clear() {
        for (EngineNPC npc : this.npcs.values()) {
            npc.destroy();
        }

        this.npcs.clear();
    }
}
