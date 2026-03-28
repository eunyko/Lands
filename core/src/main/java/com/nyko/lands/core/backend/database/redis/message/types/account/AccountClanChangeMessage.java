package com.nyko.lands.core.backend.database.redis.message.types.account;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.backend.database.redis.message.RedisMessage;
import lombok.Getter;

@Getter
public class AccountClanChangeMessage extends RedisMessage {

    private final Account account;

    public AccountClanChangeMessage(Account account) {
        super(Constant.REDIS_ACCOUNT_CLAN_CHANGE_CHANNEL);

        this.account = account;
    }
}
