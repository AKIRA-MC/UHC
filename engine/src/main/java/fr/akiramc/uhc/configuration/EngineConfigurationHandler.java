package fr.akiramc.uhc.configuration;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.mongo.ConfigurationsCollection;
import fr.akiramc.uhc.configuration.mongo.adapters.RoleTypeAdapter;
import fr.akiramc.uhc.configuration.mongo.adapters.ScenarioTypeAdapter;
import fr.akiramc.uhc.configuration.protocol.listener.CreateConfigurationListener;
import fr.akiramc.uhc.configuration.protocol.listener.DeleteConfigurationListener;
import fr.akiramc.uhc.configuration.protocol.listener.UpdateConfigurationListener;
import fr.akiramc.uhc.configuration.protocol.packet.CreateConfigurationPacket;
import fr.akiramc.uhc.configuration.protocol.packet.DeleteConfigurationPacket;
import fr.akiramc.uhc.configuration.protocol.packet.UpdateConfigurationPacket;
import fr.akiramc.uhc.game.configuration.EngineGameConfiguration;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import lombok.Getter;
import lombok.SneakyThrows;

import java.util.*;

@Getter
public class EngineConfigurationHandler implements ConfigurationHandler {
    private final GameEngine gameEngine;

    private final Gson gson;

    private final List<EngineConfiguration> savedConfigurations = new ArrayList<>();
    private final ConfigurationsCollection configurationsCollection;

    @SneakyThrows
    public EngineConfigurationHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        this.gson = new GsonBuilder()
                .registerTypeAdapter(Scenario.class, new ScenarioTypeAdapter(gameEngine))
                .registerTypeAdapter(QuickRoleInfo.class, new RoleTypeAdapter(gameEngine))
                .create();
        this.configurationsCollection = new ConfigurationsCollection(ClientAPI.getInstance().getMongoHandler(), gson);

        ProtocolHandler protocolHandler = ClientAPI.getInstance().getProtocolHandler();
        protocolHandler.registerAdapter(UpdateConfigurationPacket.class, new UpdateConfigurationListener(gameEngine));
        protocolHandler.registerAdapter(CreateConfigurationPacket.class, new CreateConfigurationListener(gameEngine));
        protocolHandler.registerAdapter(DeleteConfigurationPacket.class, new DeleteConfigurationListener(gameEngine));
    }

    public void loadSavedConfigurations(Module module) {
        this.savedConfigurations.clear();
        configurationsCollection.findConfigurations(module).doOnError(Throwable::printStackTrace).subscribe(this.savedConfigurations::add);
    }

    @Override
    public void saveConfiguration(Configuration configuration) {
        if (this.savedConfigurations.stream().anyMatch(savedConfiguration -> savedConfiguration.getId().equals(configuration.getId()))) {
            updateConfiguration(configuration);
            return;
        }

        configurationsCollection.saveConfiguration((EngineConfiguration) configuration).subscribe();
        this.savedConfigurations.add((EngineConfiguration) configuration);

        ClientAPI.getInstance().getProtocolHandler().sendPacket(new CreateConfigurationPacket((EngineConfiguration) configuration));
    }

    @Override
    public void deleteConfiguration(Configuration configuration) {
        configurationsCollection.deleteSavedConfiguration(configuration.getId()).subscribe();
        this.savedConfigurations.removeIf(savedConfiguration -> savedConfiguration.getId().equals(configuration.getId()));

        ClientAPI.getInstance().getProtocolHandler().sendPacket(new DeleteConfigurationPacket(configuration.getId()));
    }

    @Override
    public void loadConfiguration(Configuration configuration) {
        gameEngine.getGameHandler().setGameConfiguration(((EngineGameConfiguration) configuration.getGameConfiguration()).clone());
    }

    @Override
    public void updateConfiguration(Configuration configuration) {
        configuration.setLastUpdate(System.currentTimeMillis());

        configurationsCollection.saveConfiguration((EngineConfiguration) configuration).subscribe();
        this.savedConfigurations.removeIf(savedConfiguration -> savedConfiguration.getId().equals(configuration.getId()));
        this.savedConfigurations.add((EngineConfiguration) configuration);

        ClientAPI.getInstance().getProtocolHandler().sendPacket(
                new UpdateConfigurationPacket(configuration.getId(), (EngineConfiguration) configuration));
    }

    @Override
    public Configuration getSavedConfiguration(String id) {
        Optional<EngineConfiguration> optionalSavedConfiguration = this.savedConfigurations.stream()
                .filter(savedConfiguration -> savedConfiguration.getId().equals(id))
                .findFirst();

        return optionalSavedConfiguration.orElse(null);
    }

    @Override
    public Collection<Configuration> getSavedConfigurations() {
        return Collections.unmodifiableCollection(savedConfigurations);
    }

    @Override
    public void addSavedConfiguration(Configuration configuration) {
        this.savedConfigurations.removeIf(config -> config.getId().equals(configuration.getId()));
        this.savedConfigurations.add((EngineConfiguration) configuration);
    }

    @Override
    public void removeSavedConfiguration(String id) {
        this.savedConfigurations.removeIf(config -> config.getId().equals(id));
    }
}
