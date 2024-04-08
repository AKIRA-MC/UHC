package fr.akiramc.uhc.configuration.protocol.listener;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.EngineConfigurationHandler;
import fr.akiramc.uhc.configuration.protocol.packet.SavedUpdatePacket;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SavedUpdateListener implements PacketListener {
    private final GameEngine gameEngine;

    @IncomingPacketHandler
    public void onReceive(SavedUpdatePacket packet) {
        EngineConfigurationHandler savedConfigurationHandler = gameEngine.getConfigurationHandler();

        savedConfigurationHandler.addSavedConfiguration(packet.getSavedConfiguration());
    }
}
