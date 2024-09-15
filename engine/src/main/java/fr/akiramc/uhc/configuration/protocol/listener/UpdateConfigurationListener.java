package fr.akiramc.uhc.configuration.protocol.listener;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.EngineConfiguration;
import fr.akiramc.uhc.configuration.EngineConfigurationHandler;
import fr.akiramc.uhc.configuration.protocol.packet.UpdateConfigurationPacket;
import fr.akiramc.uhc.module.Module;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateConfigurationListener implements PacketListener {
    private final GameEngine gameEngine;

    @IncomingPacketHandler
    public void onReceive(UpdateConfigurationPacket packet) {
        EngineConfigurationHandler savedConfigurationHandler = gameEngine.getConfigurationHandler();
        Module module = gameEngine.getModuleHandler().getCurrentModule();
        EngineConfiguration configuration = packet.getSavedConfiguration();

        if (configuration.getModule().equalsIgnoreCase(module.getName())) {
            savedConfigurationHandler.addSavedConfiguration(configuration);
        }
    }
}
