package fr.rhodless.uhc.saves.protocol.listener;

import fr.rhodless.shared.protocol.IncomingPacketHandler;
import fr.rhodless.shared.protocol.PacketListener;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.saves.EngineSavedConfiguration;
import fr.rhodless.uhc.saves.EngineSavedConfigurationHandler;
import fr.rhodless.uhc.saves.protocol.packet.SavedUpdatePacket;

public class SavedUpdateListener implements PacketListener {

    @IncomingPacketHandler
    public void onReceive(SavedUpdatePacket packet) {
        EngineSavedConfigurationHandler savedConfigurationHandler = GameEngine.getInstance().getSavedConfigurationHandler();
        savedConfigurationHandler.getSavedConfigurations().removeIf(savedConfiguration -> savedConfiguration.getId().equals(packet.getId()));
        savedConfigurationHandler.getSavedConfigurations().add(packet.getSavedConfiguration());
    }

}
