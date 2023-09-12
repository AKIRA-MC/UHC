package fr.akiramc.uhc.saves.protocol.listener;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.saves.protocol.packet.SavedCreatePacket;

public class SavedCreateListener implements PacketListener {

    @IncomingPacketHandler
    public void onReceive(SavedCreatePacket packet) {
        GameEngine.getInstance().getSavedConfigurationHandler().addSavedConfiguration(packet.getSavedConfiguration());
    }

}
