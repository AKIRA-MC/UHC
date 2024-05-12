package fr.akiramc.uhc.configuration;

import java.util.Collection;

public interface ConfigurationHandler {
    Collection<Configuration> getSavedConfigurations();

    void addSavedConfiguration(Configuration configuration);

    void removeSavedConfiguration(String id);

    void saveConfiguration(Configuration configuration);

    void deleteConfiguration(Configuration configuration);

    void loadConfiguration(Configuration configuration);

    void updateConfiguration(Configuration configuration);

    Configuration getSavedConfiguration(String id);
}
