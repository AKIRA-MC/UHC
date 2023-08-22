package fr.rhodless.uhc.saves.mongo.adapters;

import com.google.gson.*;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.saves.mongo.JsonBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.lang.reflect.Type;

public class ScenarioTypeAdapter implements JsonSerializer<Scenario>, JsonDeserializer<Scenario> {
    @Override
    public Scenario deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();

        String scenarioName = jsonObject.get("name").getAsString();

        return GameAPI.getGameHandler().getScenarioHandler().getScenarios().stream()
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