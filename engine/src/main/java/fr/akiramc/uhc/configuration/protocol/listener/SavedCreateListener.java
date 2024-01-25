package fr.akiramc.uhc.configuration.protocol.listener;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.protocol.packet.SavedCreatePacket;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SavedCreateListener implements PacketListener {
    private final GameEngine gameEngine;

    @IncomingPacketHandler
    public void onReceive(SavedCreatePacket packet) {
        gameEngine.getSavedConfigurationHandler().addSavedConfiguration(packet.getSavedConfiguration());
    }
}
