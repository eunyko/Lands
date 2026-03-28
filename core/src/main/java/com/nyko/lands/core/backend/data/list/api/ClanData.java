package com.nyko.lands.core.backend.data.list.api;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.context.objects.clan.request.ClanRequest;
import com.nyko.lands.core.api.clan.Clan;
import com.nyko.lands.core.backend.database.mongodb.MongoDatabase;
import com.nyko.lands.core.backend.database.redis.RedisDatabase;
import com.nyko.lands.core.util.list.JsonUtil;
import com.nyko.lands.core.util.list.Validator;
import com.google.gson.JsonObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexModel;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ClanData {

    private final RedisDatabase redis;
    private final MongoCollection<Document> collection;

    private final String CLAN_KEY_FORMAT = "clan:",
            CLAN_REQUEST_KEY_FORMAT = "clan-request:";

    public ClanData(MongoDatabase mongo, RedisDatabase redis) {
        this.collection = mongo.getDatabase().getCollection(Constant.MONGODB_CLAN_COLLECTION);

        this.collection.createIndexes(Arrays.asList(
                new IndexModel(new Document("id", 1)),
                new IndexModel(new Document("name", 1)),
                new IndexModel(new Document("tag", 1))
        ));

        this.redis = redis;
    }

    public void save(Clan clan) {
        Document document = collection.find(Filters.eq("id", clan.getId().toString())).first();

        if (document == null) {
            collection.insertOne(Document.parse(sparta.GSON.toJson(clan)));

            redis.save(CLAN_KEY_FORMAT + clan.getId().toString(), clan);
        }
    }

    public Clan of(UUID id, boolean storeInRedis) {
        Clan clan = redis.load(CLAN_KEY_FORMAT + id, Clan.class);

        if (clan == null) {
            Document document = collection.find(Filters.eq("id", id.toString())).first();

            if (document != null)
                clan = sparta.GSON.fromJson(sparta.GSON.toJson(document), Clan.class);

            if (clan != null && storeInRedis)
                redis.save(CLAN_KEY_FORMAT + id, clan);
        }

        return clan;
    }

    public Clan of(UUID id) {
        return of(id, false);
    }

    public Clan getByName(String name) {
        Clan clan = listInRedis().stream().filter(search -> search.getName().equalsIgnoreCase(name)).findFirst().orElse(null);

        if (clan == null) {
            Document document = collection.find(Filters.regex("name", Validator.caseInsensitive(name))).first();

            if (document != null)
                clan = sparta.GSON.fromJson(sparta.GSON.toJson(document), Clan.class);
        }

        return clan;
    }

    public Clan getByTag(String tag) {
        Clan clan = listInRedis().stream().filter(search -> search.getName().equalsIgnoreCase(tag)).findFirst().orElse(null);

        if (clan == null) {
            Document document = collection.find(Filters.regex("tag", Validator.caseInsensitive(tag))).first();

            if (document != null)
                clan = sparta.GSON.fromJson(sparta.GSON.toJson(document), Clan.class);
        }

        return clan;
    }

    public void update(Clan clan, String field) {
        JsonObject tree = JsonUtil.jsonTree(clan);
        Object value = tree.has(field) ? JsonUtil.elementToBson(tree.get(field)) : null;

        Document document = collection.find(Filters.eq("id", clan.getId().toString())).first();

        if (document != null) {
            collection.updateOne(document, new Document(value != null ? "$set" : "$unset", new Document(field, value)));

            redis.update(CLAN_KEY_FORMAT + clan.getId().toString(), clan);
        }
    }

    public void delete(Clan clan) {
        Document document = collection.find(Filters.eq("id", clan.getId().toString())).first();

        if (document != null)
            collection.deleteOne(document);

        redis.delete(CLAN_KEY_FORMAT + clan.getId().toString());
    }

    public List<Clan> listInRedis() {
        return redis.loadAll(CLAN_KEY_FORMAT, Clan.class);
    }

    public List<Clan> list() {
        return collection.find()
                .into(new ArrayList<>())
                .stream()
                .map(document -> sparta.GSON.fromJson(sparta.GSON.toJson(document), Clan.class))
                .collect(Collectors.toList());
    }

    /* Clan Request */
    public List<ClanRequest> getRequests() {
        return redis.loadAll(CLAN_REQUEST_KEY_FORMAT, ClanRequest.class);
    }

    public boolean hasRequest(Clan clan, UUID receiver) {
        return getRequests().stream().anyMatch(request -> request.getId().equals(clan.getId()) && request.getReceiver().equals(receiver));
    }

    public ClanRequest getRequest(UUID author, UUID receiver) {
        return getRequests().stream().filter(request -> request.getAuthor().equals(author) && request.getReceiver().equals(receiver))
                .findFirst().orElse(null);
    }

    public void addRequest(ClanRequest request) {
        redis.save(CLAN_REQUEST_KEY_FORMAT + request.getIdentifier(), request, 300);
    }

    public void removeRequest(ClanRequest request) {
        redis.delete(CLAN_REQUEST_KEY_FORMAT + request.getIdentifier());
    }
}
