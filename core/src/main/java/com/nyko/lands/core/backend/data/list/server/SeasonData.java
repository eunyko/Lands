package com.nyko.lands.core.backend.data.list.server;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.backend.database.mongodb.MongoDatabase;
import com.nyko.lands.core.season.Season;
import com.nyko.lands.core.util.list.JsonUtil;
import com.google.gson.JsonObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexModel;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SeasonData {

    private final MongoCollection<Document> collection;

    public SeasonData(MongoDatabase mongo) {
        this.collection = mongo.getDatabase().getCollection(Constant.MONGODB_SEASON_COLLECTION);

        this.collection.createIndexes(Arrays.asList(
                new IndexModel(new Document("id", 1)),
                new IndexModel(new Document("name", 1))
        ));
    }

    public Season getActualSeason() {
        return list().stream().filter(season -> !season.isOver()).findFirst().orElse(null);
    }

    public void save(Season season) {
        Document document = collection.find(Filters.eq("id", season.getId())).first();

        if (document == null)
            collection.insertOne(Document.parse(sparta.GSON.toJson(season)));
    }

    public synchronized void update(Season season, String field) {
        JsonObject tree = JsonUtil.jsonTree(season);
        Object value = tree.has(field) ? JsonUtil.elementToBson(tree.get(field)) : null;

        Document document = collection.find(Filters.eq("id", season.getId())).first();

        if (document != null)
            collection.updateOne(document, new Document(value != null ? "$set" : "$unset", new Document(field, value)));
    }

    public Season of(int id) {
        Document document = collection.find(Filters.eq("id", id)).first();

        return document != null ? sparta.GSON.fromJson(sparta.GSON.toJson(document), Season.class) : null;
    }

    public int size() {
        return (int) collection.countDocuments();
    }

    public List<Season> list() {
        return collection.find()
                .into(new ArrayList<>())
                .stream()
                .map(document -> sparta.GSON.fromJson(sparta.GSON.toJson(document), Season.class))
                .collect(Collectors.toList());
    }
}
