package fr.akiramc.uhc.saves.protocol.packet;

import fr.akiramc.shared.protocol.Packet;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class SavedDeletePacket implements Packet {

    private final String id;

}
