package fr.akiramc.uhc.saves;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.config.EngineGameConfiguration;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.saves.mongo.SavedCollection;
import fr.akiramc.uhc.saves.mongo.adapters.RoleTypeAdapter;
import fr.akiramc.uhc.saves.mongo.adapters.ScenarioTypeAdapter;
import fr.akiramc.uhc.saves.protocol.packet.SavedCreatePacket;
import fr.akiramc.uhc.saves.protocol.packet.SavedDeletePacket;
import fr.akiramc.uhc.saves.protocol.packet.SavedUpdatePacket;
import lombok.Getter;
import lombok.SneakyThrows;

import java.util.*;

@Getter
public class EngineSavedConfigurationHandler implements SavedConfigurationHandler {
    private final GameEngine gameEngine;
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(Scenario.class, new ScenarioTypeAdapter())
            .registerTypeAdapter(QuickRoleInfo.class, new RoleTypeAdapter())
            .create();

    private final List<EngineSavedConfiguration> savedConfigurations = new ArrayList<>();
    private final SavedCollection savedCollection;

    @SneakyThrows
    public EngineSavedConfigurationHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        this.savedCollection = new SavedCollection(ClientAPI.getInstance().getMongoHandler(), gson);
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
