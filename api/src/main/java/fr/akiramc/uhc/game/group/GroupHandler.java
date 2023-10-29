package fr.akiramc.uhc.game.group;

import fr.akiramc.uhc.module.camp.Camp;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

public interface GroupHandler {

    /**
     *
     * Permet d'alerter les joueurs
     *
     * @return les camps.
     */
    void alertGroup();

    /**
     *
     * Permet de récupérer si le groupe est automatique.
     *
     * @return si le groupe est automatique.
     */
    boolean isAutomaticGroup();

    /**
     *
     * Permet de définir si le groupe est automatique.
     *
     * @param automaticGroup si le groupe est automatique.
     */
    void setAutomaticGroup(boolean automaticGroup);

    /**
     *
     * Permet de récupérer la distance entre les groupes.
     *
     * @return la distance entre les groupes.
     */
    int getGroupDistance();

    /**
     *
     * Permet de définir la distance entre les groupes.
     *
     * @param groupDistance la distance entre les groupes.
     */
    void setGroupDistance(int groupDistance);

    /**
     *
     * Permet de récupérer le nombre de joueurs par groupe.
     *
     * @return le nombre de joueurs par groupe.
     */
    int getGroups();

    /**
     *
     * Permet de définir le nombre de joueurs par groupe.
     *
     * @param groups le nombre de joueurs par groupe.
     */
    void setGroups(int groups);

    /**
     *
     * Permet de récupérer les paramètres de groupe.
     *
     * @return les paramètres de groupe.
     */
    Collection<GroupParameter> getGroupParameters();

    void registerParameter(GroupParameter parameter);

    void registerParameter(int groups, Predicate<?> predicate);

}
