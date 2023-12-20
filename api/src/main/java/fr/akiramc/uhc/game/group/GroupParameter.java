package fr.akiramc.uhc.game.group;

import java.util.function.Predicate;

public interface GroupParameter {

    int getGroup();

    Predicate<?> getPredicate();

}
