package fr.rhodless.uhc.saves.mongo;

import com.google.gson.Gson;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.result.UpdateResult;
import fr.rhodless.shared.mongo.MongoCollection;
import fr.rhodless.shared.mongo.MongoHandler;
import fr.rhodless.uhc.saves.EngineSavedConfiguration;
import org.bson.Document;
import reactor.core.publisher.Mono;

public class SavedCollection extends MongoCollection {
    private final Gson gson;

    public SavedCollection(MongoHandler mongoHandler, Gson gson) {
        super("saves", mongoHandler);

        this.gson = gson;
    }

    public Mono<UpdateResult> saveConfiguration(EngineSavedConfiguration config) {
        return Mono.from(collection.replaceOne(
                Filters.eq("_id", config.getId()),
                Document.parse(gson.toJson(config)),
                new ReplaceOptions().upsert(true)));
    }

    public Mono<Document> deleteSavedConfiguration(String id) {
        return this.delete(Filters.eq("_id", id));
    }
}
