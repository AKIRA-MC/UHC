package fr.akiramc.uhc.npc;

import fr.akiramc.bukkit.util.Skin;

import java.util.UUID;

public interface AttackNPCHandler {
    NPC create(String name, Skin skin);

    void delete(UUID uuid);

    void clear();
}
