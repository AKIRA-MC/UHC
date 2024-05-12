package fr.akiramc.uhc.configuration.protocol.listener;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.protocol.packet.DeleteConfigurationPacket;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteConfigurationListener implements PacketListener {
    private final GameEngine gameEngine;

    @IncomingPacketHandler
    public void onReceive(DeleteConfigurationPacket packet) {
        gameEngine.getConfigurationHandler().removeSavedConfiguration(packet.getId());
    }

}
