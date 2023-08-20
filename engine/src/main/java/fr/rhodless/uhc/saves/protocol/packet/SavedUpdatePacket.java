package fr.rhodless.uhc.saves.protocol.packet;

import fr.rhodless.shared.protocol.Packet;
import fr.rhodless.uhc.saves.EngineSavedConfiguration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class SavedUpdatePacket implements Packet {

    private final String id;
    private final EngineSavedConfiguration savedConfiguration;

}
