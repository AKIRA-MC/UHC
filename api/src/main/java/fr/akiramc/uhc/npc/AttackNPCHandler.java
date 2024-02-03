package fr.akiramc.uhc.npc;

import java.util.UUID;

public interface AttackNPCHandler {
    NPC create(String name, String skinName);

    void delete(UUID uuid);

    void clear();
}
