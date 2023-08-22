package fr.rhodless.uhc.saves.mongo.adapters;

import com.google.gson.*;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.module.role.QuickRoleInfo;
import fr.rhodless.uhc.module.role.Role;
import fr.rhodless.uhc.saves.mongo.JsonBuilder;

import java.lang.reflect.Type;

public class RoleTypeAdapter implements JsonSerializer<QuickRoleInfo>, JsonDeserializer<QuickRoleInfo> {
    @Override
    public QuickRoleInfo deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();

        String roleName = jsonObject.get("name").getAsString();

        return GameAPI.getModuleHandler().getCurrentModule().getRoles().stream()
                .filter(role -> role.getName().equals(roleName))
                .findFirst().orElse(null);
    }

    @Override
    public JsonElement serialize(QuickRoleInfo src, Type typeOfSrc, JsonSerializationContext context) {
        JsonBuilder builder = new JsonBuilder();
        builder.append("name", src.getName());

        return builder.get();
    }
}