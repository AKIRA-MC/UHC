package fr.akiramc.uhc.configuration.protocol.packet;

import fr.akiramc.shared.protocol.Packet;
import fr.akiramc.uhc.configuration.EngineSavedConfiguration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class SavedUpdatePacket implements Packet {

    private final String id;
    private final EngineSavedConfiguration savedConfiguration;

}
