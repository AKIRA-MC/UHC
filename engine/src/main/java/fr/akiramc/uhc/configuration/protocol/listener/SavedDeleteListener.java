package fr.akiramc.uhc.configuration.protocol.listener;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.protocol.packet.SavedDeletePacket;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SavedDeleteListener implements PacketListener {
    private final GameEngine gameEngine;

    @IncomingPacketHandler
    public void onReceive(SavedDeletePacket packet) {
        gameEngine.getSavedConfigurationHandler().removeSavedConfiguration(packet.getId());
    }

}
