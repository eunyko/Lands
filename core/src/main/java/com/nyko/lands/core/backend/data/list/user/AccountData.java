package com.nyko.lands.core.backend.data.list.user;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.backend.data.template.UserTemplate;
import com.nyko.lands.core.backend.database.mongodb.MongoDatabase;
import com.nyko.lands.core.backend.database.redis.RedisDatabase;
import com.nyko.lands.core.backend.database.redis.message.types.account.AccountUpdateMessage;
import com.nyko.lands.core.controller.list.AccountController;
import com.nyko.lands.core.util.list.JsonUtil;
import com.nyko.lands.core.util.list.Validator;
import com.google.gson.JsonObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexModel;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.UpdateManyModel;
import org.bson.Document;

import java.util.*;
import java.util.stream.Collectors;

public class AccountData implements UserTemplate<Account> {

    private final MongoCollection<Document> collection;
    private final RedisDatabase redis;

    private final AccountController controller;

    private final String ACCOUNT_KEY_FORMAT = "account:";

    public AccountData(MongoDatabase mongo, RedisDatabase redis) {
        this.collection = mongo.getDatabase().getCollection(Constant.MONGODB_ACCOUNTS_COLLECTION);

        this.collection.createIndexes(Arrays.asList(
                new IndexModel(new Document("id", 1)),
                new IndexModel(new Document("name", 1)),
                new IndexModel(new Document("context.ipAddress", 1))
        ));

        this.redis = redis;
        this.controller = sparta.getAccountController();
    }

    @Override
    public Account save(Account account) {
        Document data = collection.find(Filters.eq("id", account.getId().toString())).first();

        if (data == null) {
            collection.insertOne(Document.parse(sparta.GSON.toJson(account)));

            redis.save(ACCOUNT_KEY_FORMAT + account.getId().toString(), account);
            controller.save(account);
        } else
            account = sparta.GSON.fromJson(sparta.GSON.toJson(data), Account.class);

        return account;
    }

    @Override
    public void delete(Account account) {
        Document data = collection.find(Filters.eq("id", account.getId().toString())).first();

        if (data != null) {
            collection.deleteOne(data);

            redis.delete(ACCOUNT_KEY_FORMAT + account.getId().toString());
            controller.remove(account.getId());
        }
    }

    public void clearCache() {
        controller.getCache().clear();

        redis.removeAll(ACCOUNT_KEY_FORMAT);
    }

    @Override
    public void update(Account account, String field) {
        try {
            JsonObject tree = JsonUtil.jsonTree(account);

            Object value = tree.has(field) ? JsonUtil.elementToBson(tree.get(field)) : null;

            Document data = collection.find(Filters.eq("id", account.getId().toString())).first();

            if (data != null) {
                collection.updateOne(data, new Document(value != null ? "$set" : "$unset", new Document(field, value)));

                redis.update(ACCOUNT_KEY_FORMAT + account.getId().toString(), account);

                new AccountUpdateMessage(account, field, tree.get(field)).send();
            } else
                sparta.getLogger().severe("[Account-Update] Não foi possível localizar a conta de " + account.getName() + " no banco de dados.");
        } catch (Exception e) {
            e.printStackTrace();

            sparta.getLogger().severe("[Account-Update] Não foi possível atualizar o campo \"" + field + "\" na conta de " + account.getName() + "!");
        }
    }

    @Override
    public void startExpiration(Account account) {
        controller.remove(account.getId());

        redis.cache(ACCOUNT_KEY_FORMAT + account.getId(), 80);
    }

    public void removeCache(Account account) {
        controller.remove(account.getId());

        redis.delete(ACCOUNT_KEY_FORMAT + account.getId());
    }

    @Override
    public void cancelExpiration(Account account) {
        redis.persist(ACCOUNT_KEY_FORMAT + account.getId());
    }

    @Override
    public Account of(UUID id, boolean storeInRedis) {
        Account account = controller.of(id);

        if (account == null) {
            account = redis.load(ACCOUNT_KEY_FORMAT + id, Account.class);

            if (account == null) {
                Document document = collection.find(Filters.eq("id", id.toString())).first();

                if (document != null)
                    account = sparta.GSON.fromJson(sparta.GSON.toJson(document), Account.class);
            }
        }

        if (storeInRedis && account != null)
            redis.save(ACCOUNT_KEY_FORMAT + account.getId(), account);

        return account;
    }

    @Override
    public Account of(String name) {
        Account account = controller.of(name);

        if (account == null) {
            Document document = collection.find(Filters.regex("name", Validator.caseInsensitive(name))).first();

            if (document != null)
                account = sparta.GSON.fromJson(sparta.GSON.toJson(document), Account.class);
        }

        return account;
    }

    public List<Account> getAlts(String ipAddress) {
        return collection.find(Filters.eq("context.ipAddress", ipAddress))
                .hint(Document.parse("{'context.ipAddress': 1}"))
                .into(new ArrayList<>())
                .stream().map(document -> sparta.GSON.fromJson(sparta.GSON.toJson(document), Account.class))
                .collect(Collectors.toList());
    }

    public boolean isExceededAccountLimit(String name, String ipAddress) {
        final int altSize = getAlts(ipAddress).size(),
                accountLimit = 3;

        Document document = collection.find(Filters.regex("name", Validator.caseInsensitive(name))).first();

        return document == null && altSize >= accountLimit;
    }

    @Override
    public List<Account> list() {
        return collection.find()
                .into(new ArrayList<>())
                .stream().map(document -> sparta.GSON.fromJson(sparta.GSON.toJson(document), Account.class))
                .collect(Collectors.toList());
    }

    @Override
    public void bulkWrite(List<UpdateManyModel<Document>> modelList) {
        collection.bulkWrite(modelList);
    }

    @Override
    public Collection<Account> ranking(String field, int limit) {
        return collection.find()
                .sort(Sorts.descending(field))
                .limit(limit * 2)
                .into(new ArrayList<>())
                .stream().map(document -> sparta.GSON.fromJson(sparta.GSON.toJson(document), Account.class))
                .collect(Collectors.toList());
    }
}
