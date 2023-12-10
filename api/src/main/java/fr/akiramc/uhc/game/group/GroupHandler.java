package fr.akiramc.uhc.game.group;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Predicate;

public interface GroupHandler {

    void startGroupRunnable();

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
    int getGroupSize();

    /**
     *
     * Permet de définir le nombre de joueurs par groupe.
     *
     * @param groups le nombre de joueurs par groupe.
     */
    void setGroupSize(int groups);

    /**
     *
     * Permet de récupérer les paramètres de groupe.
     *
     * @return les paramètres de groupe.
     */
    Collection<GroupParameter> getGroupParameters();

    void registerParameter(GroupParameter parameter);

    void registerParameter(int groups, Predicate<?> predicate);

    Collection<Group> getGroups();

    Group getGroup(Player player);

    Group getGroup(UUID uniqueId);

}
