package fr.akiramc.uhc.configuration;

import java.util.Collection;

public interface ConfigurationHandler {
    Collection<SavedConfiguration> getSavedConfigurations();

    void addSavedConfiguration(SavedConfiguration configuration);

    void removeSavedConfiguration(String id);

    void saveConfiguration(SavedConfiguration configuration);

    void deleteConfiguration(SavedConfiguration configuration);

    void loadConfiguration(SavedConfiguration configuration);

    void updateConfiguration(SavedConfiguration configuration);

    SavedConfiguration getSavedConfiguration(String id);
}
