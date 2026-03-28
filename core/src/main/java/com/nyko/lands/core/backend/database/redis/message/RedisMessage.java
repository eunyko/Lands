package com.nyko.lands.core.backend.database.redis.message;

import com.nyko.lands.core.sparta;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RedisMessage {

    private final String channel;

    public void send() {
        sparta.getRedis().publish(channel, sparta.GSON.toJson(this));
    }
}
