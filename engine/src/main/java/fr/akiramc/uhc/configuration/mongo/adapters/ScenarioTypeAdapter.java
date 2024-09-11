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
    public Scenario deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        String scenarioName = jsonElement.getAsJsonObject().get("name").getAsString();
        return gameEngine.getGameHandler().getScenarioHandler().getScenarios().stream()
                .filter(scenario -> scenario.getName().equalsIgnoreCase(scenarioName))
                .findFirst().orElse(null);
    }

    @Override
    public JsonElement serialize(Scenario scenario, Type type, JsonSerializationContext jsonSerializationContext) {
        JsonBuilder builder = new JsonBuilder();
        builder.append("name", scenario.getName());
        return builder.get();
    }
}