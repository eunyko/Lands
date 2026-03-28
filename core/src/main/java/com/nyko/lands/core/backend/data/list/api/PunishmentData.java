package com.nyko.lands.core.backend.data.list.api;

import com.google.gson.JsonObject;
import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.api.punishment.Punishment;
import com.nyko.lands.core.api.punishment.objects.enums.PunishmentCategory;
import com.nyko.lands.core.backend.database.mongodb.MongoDatabase;
import com.nyko.lands.core.util.list.JsonUtil;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexModel;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class PunishmentData {

    private final MongoCollection<Document> collection;

    public PunishmentData(MongoDatabase mongoDB) {
        this.collection = mongoDB.getDatabase().getCollection(Constant.MONGODB_PUNISHMENTS_COLLECTION);

        this.collection.createIndexes(Arrays.asList(
                new IndexModel(new Document("id", 1)),
                new IndexModel(new Document("player", 1)),
                new IndexModel(new Document("author", 1))
        ));
    }

    public void save(Punishment punishment) {
        Document document = collection.find(Filters.eq("id", punishment.getId())).first();

        if (document == null) {
            collection.insertOne(Document.parse(sparta.GSON.toJson(punishment)));

            Account player = sparta.getAccountData().of(punishment.getPlayer());

            if (player != null)
                player.addPunishmentToHistory(punishment);
        }
    }

    public void delete(Punishment punishment) {
        collection.deleteOne(Filters.eq("id", punishment.getId()));
    }

    public synchronized void update(Punishment punishment, String field) {
        JsonObject tree = JsonUtil.jsonTree(punishment);
        Object value = tree.has(field) ? JsonUtil.elementToBson(tree.get(field)) : null;

        Document document = collection.find(Filters.eq("id", punishment.getId())).first();

        if (document != null)
            collection.updateOne(document, new Document(value != null ? "$set" : "$unset", new Document(field, value)));
    }

    public boolean has(UUID player, PunishmentCategory category) {
        return of(player, category) != null;
    }

    public Punishment of(String ip, PunishmentCategory category) {
        Punishment punishment = listAssets(category).stream()
                .filter(search -> search.getIp() != null && search.getIp().equalsIgnoreCase(ip) && search.isValid())
                .findFirst()
                .orElse(null);

        if (punishment != null && punishment.hasExpired()) {
            punishment.revoke(Constant.DEFAULT_ID, "Expirado");

            Account target = sparta.getAccountData().of(punishment.getPlayer(), false);

            if (target != null)
                target.updatePunishment(punishment);

            return null;
        }

        return punishment;
    }

    public Punishment of(UUID player, PunishmentCategory category) {
        return listAssets(category).stream()
                .filter(punishment -> punishment.getPlayer().equals(player) && punishment.isValid())
                .findFirst()
                .orElse(null);
    }

    public List<Punishment> listAssets(PunishmentCategory category) {
        return list(category).stream().filter(punishment -> punishment.isValid() && !punishment.getRevocation().isValid()).collect(Collectors.toList());
    }

    public List<Punishment> list() {
        return collection.find()
                .into(new ArrayList<>())
                .stream()
                .map(document -> sparta.GSON.fromJson(sparta.GSON.toJson(document), Punishment.class))
                .collect(Collectors.toList());
    }

    public List<Punishment> list(PunishmentCategory category) {
        return list().stream().filter(punishment -> punishment.getCategory().equals(category)).collect(Collectors.toList());
    }
}
