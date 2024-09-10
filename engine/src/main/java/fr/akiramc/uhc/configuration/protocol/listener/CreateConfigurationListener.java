package fr.akiramc.uhc.configuration.protocol.listener;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.EngineConfiguration;
import fr.akiramc.uhc.configuration.protocol.packet.CreateConfigurationPacket;
import fr.akiramc.uhc.module.Module;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateConfigurationListener implements PacketListener {
    private final GameEngine gameEngine;

    @IncomingPacketHandler
    public void onReceive(CreateConfigurationPacket packet) {
        EngineConfiguration configuration = packet.getSavedConfiguration();
        Module module = gameEngine.getModuleHandler().getCurrentModule();

        if (configuration.getModule().equalsIgnoreCase(module.getName())) {
            gameEngine.getConfigurationHandler().addSavedConfiguration(configuration);
        }
    }
}
