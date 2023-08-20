package fr.rhodless.uhc.saves.protocol.listener;

import fr.rhodless.shared.protocol.IncomingPacketHandler;
import fr.rhodless.shared.protocol.PacketListener;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.saves.protocol.packet.SavedDeletePacket;

public class SavedDeleteListener implements PacketListener {

    @IncomingPacketHandler
    public void onReceive(SavedDeletePacket packet){
        GameEngine.getInstance().getSavedConfigurationHandler().getSavedConfigurations().removeIf(savedConfiguration -> savedConfiguration.getId().equals(packet.getId()));
    }

}
