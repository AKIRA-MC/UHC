package fr.rhodless.uhc.saves;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface SavedConfigurationHandler {
    /**
     * Permet de récupérer la liste des configurations sauvegardées.
     *
     * @return la liste des configurations sauvegardées
     */
    Collection<SavedConfiguration> getSavedConfigurations();

    void addSavedConfiguration(SavedConfiguration configuration);

    void removeSavedConfiguration(String id);

    /**
     * Permet de sauvegarder une configuration.
     *
     * @param configuration la configuration à sauvegarder
     */
    void saveConfiguration(SavedConfiguration configuration);

    /**
     * Permet de supprimer une configuration.
     *
     * @param configuration la configuration à supprimer
     */
    void deleteConfiguration(SavedConfiguration configuration);

    /**
     * Permet de charger une configuration.
     *
     * @param configuration la configuration à charger
     */
    void loadConfiguration(SavedConfiguration configuration);

    void updateConfiguration(SavedConfiguration configuration);

    SavedConfiguration getSavedConfiguration(String id);

    /**
     * Permet de vérifier si une configuration existe.
     * Cette méthode vérifie sur l'uuid de la configuration est déjà utilisée.
     *
     * @param configuration la configuration à vérifier
     * @return true si la configuration existe
     */
    boolean exists(SavedConfiguration configuration);
}
