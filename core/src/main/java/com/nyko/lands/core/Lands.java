package com.nyko.lands.core;

import com.nyko.lands.core.api.mojang.MojangApi;
import com.nyko.lands.core.backend.data.list.api.*;
import com.nyko.lands.core.backend.data.list.server.RouteData;
import com.nyko.lands.core.backend.data.list.server.SeasonData;
import com.nyko.lands.core.backend.data.list.server.ServerData;
import com.nyko.lands.core.backend.data.list.user.AccountData;
import com.nyko.lands.core.backend.data.list.user.arcade.list.AquaticData;
import com.nyko.lands.core.backend.data.list.user.arcade.list.BedWarsData;
import com.nyko.lands.core.backend.data.list.user.arcade.list.DuelsData;
import com.nyko.lands.core.backend.data.list.user.arcade.list.PvPData;
import com.nyko.lands.core.backend.database.mongodb.MongoDatabase;
import com.nyko.lands.core.backend.database.redis.RedisDatabase;
import com.nyko.lands.core.controller.list.AccountController;
import com.nyko.lands.core.controller.list.CollectibleController;
import com.nyko.lands.core.controller.list.MemberController;
import com.nyko.lands.core.server.Server;
import com.nyko.lands.core.server.type.ServerType;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Duration;
import java.time.Instant;
import java.util.Random;
import java.util.TimeZone;
import java.util.UUID;
import java.util.logging.Logger;

public class sparta {

    @Getter
    @Setter
    private static Platform platform;

    @Getter
    @Setter
    private static Logger logger;

    @Getter
    @Setter
    private static JavaPlugin javaPlugin;

    /* Database */
    @Getter
    @Setter
    private static MongoDatabase mongo;

    @Getter
    @Setter
    private static RedisDatabase redis;

    @Getter
    @Setter
    private static ServerData serverData;

    @Getter
    @Setter
    private static SeasonData seasonData;

    @Getter
    @Setter
    private static ReportData reportData;

    @Getter
    @Setter
    private static AccountData accountData;

    @Getter
    @Setter
    private static RouteData routeData;

    @Getter
    @Setter
    private static ClanData clanData;

    @Getter
    @Setter
    private static ArcadeData arcadeData;

    @Getter
    @Setter
    private static DuelsData duelsData;

    @Getter
    @Setter
    private static PvPData pvpData;

    @Getter
    @Setter
    private static BedWarsData bedWarsData;

    @Getter
    @Setter
    private static AquaticData aquaticData;

    @Getter
    @Setter
    private static PartyData partyData;

    @Getter
    @Setter
    private static PunishmentData punishmentData;

    @Getter
    @Setter
    private static RedirectData redirectData;

    @Getter
    @Setter
    private static ReconnectData reconnectData;

    @Getter
    @Setter
    private static SkinCacheData skinCacheData;

    @Getter
    @Setter
    private static ServerType serverType = ServerType.BUNGEE;

    @Getter
    @Setter
    private static int serverId = 0, serverPort = 25565;

    /* Controllers */
    @Getter
    private final static AccountController accountController = new AccountController();

    @Getter
    private final static MemberController memberController = new MemberController();

    @Getter
    private final static CollectibleController collectibleController = new CollectibleController();

    /* Util Variables */
    public static Gson GSON = new Gson();
    public static JsonParser PARSER = new JsonParser();

    public static Random RANDOM = new Random();

    public static MojangApi MOJANG_API = new MojangApi();

    public static Server getLocalServer() {
        return serverData.local();
    }

    public static boolean isUntouchable(UUID id) {
        return Constant.DEVELOPERS_IDS.contains(id);
    }

    public static void load(Platform platform, ServerData serverData, Logger logger) {
        logger.info("Iniciando Core...");

        /* Configure Server */
        setPlatform(platform);
        setLogger(logger);

        TimeZone.setDefault(TimeZone.getTimeZone("GMT-3"));

        /* Configure Database */
        MongoDatabase mongo = new MongoDatabase(
                "mongodb://sparta:iyYgAd6TN}trgGO3@database.elgaehost.com.br:27017/?directConnection=true&serverSelectionTimeoutMS=2000&appName=mongosh+2.3.8",
                Constant.MONGODB_DATABASE_NAME.toLowerCase());

        mongo.load();

        RedisDatabase redis = new RedisDatabase(false);
        redis.load();

        setMongo(mongo);
        setRedis(redis);

        /* Datas */
        setServerData(serverData);
        setSeasonData(new SeasonData(mongo));

        setRouteData(new RouteData(redis));
        setArcadeData(new ArcadeData(redis));
        setReportData(new ReportData(redis));
        setClanData(new ClanData(mongo, redis));
        setPartyData(new PartyData(redis));
        setPunishmentData(new PunishmentData(mongo));
        setRedirectData(new RedirectData(redis));
        setReconnectData(new ReconnectData(redis));
        setSkinCacheData(new SkinCacheData(redis));

        setAccountData(new AccountData(mongo, redis));

        /* Arcade Datas */
        setDuelsData(new DuelsData(mongo, redis));
        setPvpData(new PvPData(mongo, redis));
        setBedWarsData(new BedWarsData(mongo, redis));
        setAquaticData(new AquaticData(mongo, redis));

        logger.info("Core iniciado com sucesso.");
    }

    public static void unload() {
        logger.info("Cancelando serviços...");

        serverData.stop();

        mongo.unload();
        redis.unload();

        logger.info("Serviços cancelados com sucesso.");
    }

    public static void scan(String title, Instant started) {
        logger.info("[Scan/" + title + "] Examined with " + Duration.between(started, Instant.now()).toMillis() + " ms!");
    }

    public static void message(String... texts) {
        for (String text : texts)
            logger.info(text);
    }
}
