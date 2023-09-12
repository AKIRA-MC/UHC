package fr.akiramc.uhc.saves.protocol.listener;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.saves.protocol.packet.SavedDeletePacket;

public class SavedDeleteListener implements PacketListener {

    @IncomingPacketHandler
    public void onReceive(SavedDeletePacket packet) {
        GameEngine.getInstance().getSavedConfigurationHandler().removeSavedConfiguration(packet.getId());
    }

}
