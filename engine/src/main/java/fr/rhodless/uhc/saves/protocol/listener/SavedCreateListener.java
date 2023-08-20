package fr.rhodless.uhc.saves.protocol.listener;

import fr.rhodless.shared.protocol.IncomingPacketHandler;
import fr.rhodless.shared.protocol.PacketListener;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.saves.protocol.packet.SavedCreatePacket;

public class SavedCreateListener implements PacketListener {

    @IncomingPacketHandler
    public void onReceive(SavedCreatePacket packet){
        GameEngine.getInstance().getSavedConfigurationHandler().getSavedConfigurations().add(packet.getSavedConfiguration());
    }

}
