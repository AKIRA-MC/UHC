package fr.akiramc.uhc.configuration.mongo.adapters;

import com.google.gson.*;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.mongo.JsonBuilder;
import fr.akiramc.uhc.game.scenario.Scenario;
import lombok.RequiredArgsConstructor;

import java.lang.reflect.Type;

@RequiredArgsConstructor
public class ScenarioTypeAdapter implements JsonSerializer<Scenario>, JsonDeserializer<Scenario> {
    private final GameEngine gameEngine;

    @Override
    public Scenario deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();

        String scenarioName = jsonObject.get("name").getAsString();

        return gameEngine.getGameHandler().getScenarioHandler().getScenarios().stream()
                .filter(scenario -> scenario.getName().equals(scenarioName))
                .findFirst().orElse(null);
    }

    @Override
    public JsonElement serialize(Scenario src, Type typeOfSrc, JsonSerializationContext context) {
        JsonBuilder builder = new JsonBuilder();
        builder.append("name", src.getName());

        return builder.get();
    }
}