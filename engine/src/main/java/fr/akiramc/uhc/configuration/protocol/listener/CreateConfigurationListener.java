package fr.akiramc.uhc.configuration.protocol.listener;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.protocol.packet.CreateConfigurationPacket;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateConfigurationListener implements PacketListener {
    private final GameEngine gameEngine;

    @IncomingPacketHandler
    public void onReceive(CreateConfigurationPacket packet) {
        gameEngine.getConfigurationHandler().addSavedConfiguration(packet.getSavedConfiguration());
    }
}
