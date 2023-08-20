package fr.rhodless.uhc.saves;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mongodb.client.model.Filters;
import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.mongo.collections.SavedCollection;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.config.GameConfiguration;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.config.EngineGameConfiguration;
import fr.rhodless.uhc.saves.protocol.packet.SavedCreatePacket;
import fr.rhodless.uhc.saves.protocol.packet.SavedDeletePacket;
import fr.rhodless.uhc.saves.protocol.packet.SavedUpdatePacket;
import lombok.Getter;
import lombok.SneakyThrows;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
public class EngineSavedConfigurationHandler implements SavedConfigurationHandler {
    private final GameEngine plugin;
    private final Gson gson = new GsonBuilder().create();

    private final List<EngineSavedConfiguration> savedConfigurations = new ArrayList<>();
    private final SavedCollection savedCollection = ClientAPI.getInstance().getMongoHandler().getSavedCollection();

    @SneakyThrows
    public EngineSavedConfigurationHandler(GameEngine plugin) {
        this.plugin = plugin;
        savedCollection.findAll(EngineSavedConfiguration.class).subscribe(savedConfigurations::add);
    }

    @Override
    public void saveConfiguration(SavedConfiguration configuration) {
        savedCollection.saveConfiguration(configuration.getId(), configuration).subscribe();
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
        GameAPI.getGameHandler().setGameConfiguration(configuration.getGameConfiguration());
    }

    @Override
    public void updateConfiguration(SavedConfiguration configuration) {
        configuration.setLastUpdate(System.currentTimeMillis());

        savedCollection.updateSavedConfiguration(configuration.getId(), configuration).subscribe();
        this.savedConfigurations.removeIf(savedConfiguration -> savedConfiguration.getId().equals(configuration.getId()));
        this.savedConfigurations.add((EngineSavedConfiguration) configuration);

        ClientAPI.getInstance().getProtocolHandler().sendPacket(new SavedUpdatePacket(configuration.getId(), (EngineSavedConfiguration) configuration));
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

    public List<SavedConfiguration> getSavedConfigurations() {
        return new ArrayList<>(savedConfigurations);
    }

}
