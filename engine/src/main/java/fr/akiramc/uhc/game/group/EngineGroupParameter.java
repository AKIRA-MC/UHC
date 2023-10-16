package fr.akiramc.uhc.game.group;

import fr.akiramc.uhc.module.camp.Camp;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.function.Predicate;

@Getter
@RequiredArgsConstructor
public class EngineGroupParameter implements GroupParameter {

    private final int group;
    private final Predicate<?> predicate;

}
