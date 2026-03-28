package com.nyko.lands.core.backend.database.redis.message.types.route.arcade;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.arcade.route.ArcadeRouteContext;
import com.nyko.lands.core.backend.database.redis.message.RedisMessage;
import lombok.Getter;

@Getter
public class ArenaPartyWarpMessage extends RedisMessage {

    private final Account receiver;
    private final ArcadeRouteContext route;

    public ArenaPartyWarpMessage(Account receiver, ArcadeRouteContext route) {
        super(Constant.REDIS_ARENA_PARTY_WARP_CHANNEL);

        this.receiver = receiver;
        this.route = route;
    }
}
