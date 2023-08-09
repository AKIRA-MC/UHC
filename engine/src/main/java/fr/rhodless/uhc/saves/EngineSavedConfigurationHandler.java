package fr.rhodless.uhc.saves;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.config.GameConfiguration;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.config.EngineGameConfiguration;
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

    private final List<EngineGameConfiguration> savedConfigurations = new ArrayList<>();

    @SneakyThrows
    public EngineSavedConfigurationHandler(GameEngine plugin) {
        this.plugin = plugin;

        /*File file = new File(GameAPI.getPlugin().getDataFolder().getAbsolutePath() + "/configs");
        if (!file.exists() || !file.isDirectory()) {
            file.mkdir();
        }

        // only accept json files
        File[] foundFiles = file.listFiles(pathname -> pathname.getName().endsWith(".json"));
        if (foundFiles == null) return;

        for (File files : foundFiles) {
            JSONParser parser = new JSONParser();
            Reader reader = new FileReader(files);

            JSONObject jsonObject = (JSONObject) parser.parse(reader);
            EngineGameConfiguration config = gson.fromJson(jsonObject.toJSONString(), EngineGameConfiguration.class);
            this.savedConfigurations.add(config);
        }*/
    }

    @Override
    @SneakyThrows
    public void saveConfiguration(GameConfiguration configuration) {
        File file = new File(GameAPI.getPlugin().getDataFolder().getAbsolutePath() + "/configs/" + configuration.getUniqueId() + ".json");
        file.createNewFile();

        EngineGameConfiguration config = (EngineGameConfiguration) configuration;
        FileWriter writer = new FileWriter(file);
        writer.write(gson.toJson(config));
        writer.close();

        this.savedConfigurations.add(config);
    }

    @Override
    public void deleteConfiguration(GameConfiguration configuration) {
        File file = new File(GameAPI.getPlugin().getDataFolder().getAbsolutePath() + "/configs/" + configuration.getUniqueId() + ".json");
        if (file.exists()) {
            file.delete();
        }

        this.savedConfigurations.remove((EngineGameConfiguration) configuration);
    }

    @Override
    public void loadConfiguration(GameConfiguration configuration) {
        this.plugin.getGameHandler().setGameConfiguration(configuration);
    }

    @Override
    public boolean exists(GameConfiguration configuration) {
        for (EngineGameConfiguration config : this.savedConfigurations) {
            if (config.getUniqueId().equals(configuration.getUniqueId())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<GameConfiguration> getSavedConfigurations() {
        return new ArrayList<>(this.savedConfigurations);
    }
}
