package fr.akiramc.uhc.configuration.protocol.packet;

import fr.akiramc.shared.protocol.Packet;
import fr.akiramc.uhc.configuration.EngineConfiguration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class UpdateConfigurationPacket implements Packet {

    private final String id;
    private final EngineConfiguration savedConfiguration;

}
