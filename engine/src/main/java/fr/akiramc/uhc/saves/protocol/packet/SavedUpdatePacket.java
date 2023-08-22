package fr.akiramc.uhc.saves.protocol.packet;

import fr.akiramc.shared.protocol.Packet;
import fr.akiramc.uhc.saves.EngineSavedConfiguration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class SavedUpdatePacket implements Packet {

    private final String id;
    private final EngineSavedConfiguration savedConfiguration;

}
