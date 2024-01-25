package fr.akiramc.uhc.configuration;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.mongo.SavedCollection;
import fr.akiramc.uhc.configuration.mongo.adapters.RoleTypeAdapter;
import fr.akiramc.uhc.configuration.protocol.listener.SavedCreateListener;
import fr.akiramc.uhc.configuration.protocol.listener.SavedDeleteListener;
import fr.akiramc.uhc.configuration.protocol.listener.SavedUpdateListener;
import fr.akiramc.uhc.configuration.protocol.packet.SavedCreatePacket;
import fr.akiramc.uhc.configuration.protocol.packet.SavedDeletePacket;
import fr.akiramc.uhc.game.configuration.EngineGameConfiguration;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.configuration.mongo.adapters.ScenarioTypeAdapter;
import fr.akiramc.uhc.configuration.protocol.packet.SavedUpdatePacket;
import lombok.Getter;
import lombok.SneakyThrows;

import java.util.*;

@Getter
public class EngineSavedConfigurationHandler implements SavedConfigurationHandler {
    private final GameEngine gameEngine;

    private final Gson gson;

    private final List<EngineSavedConfiguration> savedConfigurations = new ArrayList<>();
    private final SavedCollection savedCollection;

    @SneakyThrows
    public EngineSavedConfigurationHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        this.gson = new GsonBuilder()
                .registerTypeAdapter(Scenario.class, new ScenarioTypeAdapter(gameEngine))
                .registerTypeAdapter(QuickRoleInfo.class, new RoleTypeAdapter(gameEngine))
                .create();
        this.savedCollection = new SavedCollection(ClientAPI.getInstance().getMongoHandler(), gson);

        ProtocolHandler protocolHandler = ClientAPI.getInstance().getProtocolHandler();
        protocolHandler.registerAdapter(SavedUpdatePacket.class, new SavedUpdateListener(gameEngine));
        protocolHandler.registerAdapter(SavedCreatePacket.class, new SavedCreateListener(gameEngine));
        protocolHandler.registerAdapter(SavedDeletePacket.class, new SavedDeleteListener(gameEngine));
    }

    public void loadSavedConfiguration() {
        savedCollection.findAll(EngineSavedConfiguration.class).subscribe(savedConfigurations::add);
    }

    @Override
    public void saveConfiguration(SavedConfiguration configuration) {
        savedCollection.saveConfiguration((EngineSavedConfiguration) configuration).subscribe();
        this.savedConfigurations.add((EngineSavedConfiguration) configuration);

        ClientAPI.getInstance().getProtocolHandler().sendPacket(new SavedCreatePacket((EngineSavedConfiguration) configuration));
    }

    @Override
    public void deleteConfiguration(SavedConfiguration configuration) {
        savedCollection.deleteSavedConfiguration(configuration.getId()).subscribe();
        this.savedConfigurations.removeIf(savedConfiguration -> savedConfiguration.getId().equals(configuration.getId()));

        ClientAPI.getInstance().getProtocolHandler().sendPacket(new SavedDeletePacket(configuration.getId()));
    }

    @Override
    public void loadConfiguration(SavedConfiguration configuration) {
        GameAPI.getGameHandler().setGameConfiguration(((EngineGameConfiguration) configuration.getGameConfiguration()).clone());
    }

    @Override
    public void updateConfiguration(SavedConfiguration configuration) {
        configuration.setLastUpdate(System.currentTimeMillis());

        savedCollection.saveConfiguration((EngineSavedConfiguration) configuration).subscribe();
        this.savedConfigurations.removeIf(savedConfiguration -> savedConfiguration.getId().equals(configuration.getId()));
        this.savedConfigurations.add((EngineSavedConfiguration) configuration);

        ClientAPI.getInstance().getProtocolHandler().sendPacket(
                new SavedUpdatePacket(configuration.getId(), (EngineSavedConfiguration) configuration));
    }

    @Override
    public SavedConfiguration getSavedConfiguration(String id) {
        Optional<EngineSavedConfiguration> optionalSavedConfiguration = this.savedConfigurations.stream()
                .filter(savedConfiguration -> savedConfiguration.getId().equals(id))
                .findFirst();

        return optionalSavedConfiguration.orElse(null);
    }

    @Override
    public boolean exists(SavedConfiguration configuration) {
        return getSavedConfiguration(configuration.getId()) != null;
    }

    @Override
    public Collection<SavedConfiguration> getSavedConfigurations() {
        return Collections.unmodifiableCollection(savedConfigurations);
    }

    @Override
    public void addSavedConfiguration(SavedConfiguration savedConfiguration) {
        this.savedConfigurations.removeIf(config -> config.getId().equals(savedConfiguration.getId()));
        this.savedConfigurations.add((EngineSavedConfiguration) savedConfiguration);
    }

    @Override
    public void removeSavedConfiguration(String id) {
        this.savedConfigurations.removeIf(config -> config.getId().equals(id));
    }
}
