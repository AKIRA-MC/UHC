package fr.akiramc.uhc.game.whitelist;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class EngineWhitelistPlayer implements WhitelistPlayer {
    private final String name;
    private final WhitelistState state;
}
