package fr.akiramc.uhc.configuration.mongo;

import com.google.gson.Gson;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.result.UpdateResult;
import fr.akiramc.shared.mongo.MongoCollection;
import fr.akiramc.shared.mongo.MongoHandler;
import fr.akiramc.uhc.configuration.EngineConfiguration;
import org.bson.Document;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class ConfigurationsCollection extends MongoCollection {
    private final Gson gson;

    public ConfigurationsCollection(MongoHandler mongoHandler, Gson gson) {
        super("saves", mongoHandler);

        this.gson = gson;
    }

    public Mono<UpdateResult> saveConfiguration(EngineConfiguration config) {
        return Mono.from(collection.replaceOne(
                Filters.eq("_id", config.getId()),
                Document.parse(gson.toJson(config)),
                new ReplaceOptions().upsert(true)));
    }

    @Override
    public <T> Flux<T> findAll(Class<T> clazz) {
        return Flux.from(collection.find()).map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), clazz));
    }

    public Mono<Document> deleteSavedConfiguration(String id) {
        return this.delete(Filters.eq("_id", id));
    }
}
