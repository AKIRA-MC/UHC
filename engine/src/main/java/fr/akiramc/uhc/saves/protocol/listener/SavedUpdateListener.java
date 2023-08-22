package fr.akiramc.uhc.saves.protocol.listener;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.saves.EngineSavedConfigurationHandler;
import fr.akiramc.uhc.saves.protocol.packet.SavedUpdatePacket;

public class SavedUpdateListener implements PacketListener {

    @IncomingPacketHandler
    public void onReceive(SavedUpdatePacket packet) {
        EngineSavedConfigurationHandler savedConfigurationHandler = GameEngine.getInstance().getSavedConfigurationHandler();

        savedConfigurationHandler.addSavedConfiguration(packet.getSavedConfiguration());
    }

}
