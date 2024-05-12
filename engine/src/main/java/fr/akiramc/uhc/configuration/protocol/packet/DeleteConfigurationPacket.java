package fr.akiramc.uhc.configuration.protocol.packet;

import fr.akiramc.shared.protocol.Packet;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class DeleteConfigurationPacket implements Packet {

    private final String id;

}
