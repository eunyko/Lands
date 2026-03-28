package com.nyko.lands.core.bungee;

import com.nyko.lands.core.bungee.bot.Bot;
import com.nyko.lands.core.bungee.bot.command.structure.manager.SlashCommandManager;
import com.nyko.lands.core.bungee.server.BungeeServer;
import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.backend.database.redis.listener.RedisListener;
import com.nyko.lands.core.bungee.command.structure.BungeeCommandHandler;
import com.nyko.lands.core.bungee.listener.handler.ListenerHandler;
import com.nyko.lands.core.bungee.service.filter.BungeeLogFilter;
import com.nyko.lands.core.bungee.service.redis.BungeeRedis;
import com.nyko.lands.core.bungee.service.task.UpdateTask;
import com.nyko.lands.core.server.Server;
import lombok.Getter;
import net.md_5.bungee.api.plugin.Plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

public class BungeeCore extends Plugin {

    @Getter
    private static BungeeCore instance;

    @Getter
    private Bot bot;

    @Override
    public void onLoad() {
        getLogger().info("Iniciando Bungee...");

        instance = this;

        new BungeeLogFilter().registerFilter();

        sparta.load(new BungeePlatform(this), new BungeeServer(), getLogger());

        sparta.getPartyData().clear();
        sparta.getAccountData().clearCache();
    }

    @Override
    public void onEnable() {
        sparta.getServerData().start(2024);

        new BungeeCommandHandler(this).handle(Constant.SOURCE_DIR + ".core.bungee.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".core.bungee");

        sparta.getPlatform().runAsync(() -> new RedisListener(new BungeeRedis(), Constant.REDIS_CHANNELS).load());

        getProxy().getScheduler().schedule(this, new UpdateTask(), 0, 1, TimeUnit.SECONDS);

        this.bot = new Bot();

        SlashCommandManager.handle(Constant.SOURCE_DIR + ".core.bungee.bot.command.list");

        getLogger().info("Bungee iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        if (bot != null)
            bot.disconnect();

        sparta.getSkinCacheData().clear();

        sparta.unload();
    }
}
