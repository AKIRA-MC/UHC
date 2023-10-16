package fr.akiramc.uhc.game.group;

import fr.akiramc.uhc.module.camp.Camp;

import java.util.List;
import java.util.function.Predicate;

public interface GroupParameter {

    int getGroup();

    Predicate<?> getPredicate();

}
