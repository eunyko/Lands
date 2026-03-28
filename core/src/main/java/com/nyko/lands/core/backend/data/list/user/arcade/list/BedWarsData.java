package com.nyko.lands.core.backend.data.list.user.arcade.list;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.backend.data.list.user.arcade.MemberData;
import com.nyko.lands.core.backend.database.mongodb.MongoDatabase;
import com.nyko.lands.core.backend.database.redis.RedisDatabase;
import com.nyko.lands.core.member.list.bedwars.BedMember;

public class BedWarsData extends MemberData<BedMember> {

    public BedWarsData(MongoDatabase mongo, RedisDatabase redis) {
        super(mongo, redis, Constant.MONGODB_MEMBER_BEDWARS_COLLECTION);
    }
}
