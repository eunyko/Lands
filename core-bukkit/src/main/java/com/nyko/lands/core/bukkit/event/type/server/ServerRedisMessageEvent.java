package com.nyko.lands.core.bukkit.event.type.server;

import com.nyko.lands.core.sparta;
import com.nyko.lands.core.bukkit.event.EventHandler;
import com.google.gson.JsonObject;
import lombok.Getter;

@Getter
public class ServerRedisMessageEvent extends EventHandler {

    private final String channel;
    private final String message;

    private final JsonObject json;

    public ServerRedisMessageEvent(String channel, String message) {
        this.channel = channel;
        this.message = message;

        this.json = sparta.PARSER.parse(message).getAsJsonObject();
    }
}
