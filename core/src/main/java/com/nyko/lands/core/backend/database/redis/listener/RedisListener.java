package com.nyko.lands.core.backend.database.redis.listener;

import com.nyko.lands.core.sparta;
import com.nyko.lands.core.backend.database.redis.RedisDatabase;
import lombok.Getter;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;

import java.util.logging.Level;

@Getter
public class RedisListener {

    private final RedisDatabase redis;
    private final JedisPubSub pubSub;

    private final String[] channels;

    public RedisListener(JedisPubSub pubSub, String... channels) {
        this.redis = sparta.getRedis();

        this.pubSub = pubSub;

        this.channels = channels;
    }

    public void load() {
        try (Jedis jedis = redis.getPool().getResource()) {
            try {
                jedis.subscribe(pubSub, channels);
            } catch (Exception e) {
                sparta.getLogger().log(Level.SEVERE, "Não foi possível registar os canais do Redis...", e);

                try {
                    pubSub.unsubscribe();
                } catch (Exception ignored) {
                }

                load();
            }
        }
    }
}