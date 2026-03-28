package com.nyko.lands.core.backend.database.redis.message.types.account;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.backend.database.redis.message.RedisMessage;
import lombok.Getter;

@Getter
public class AccountSkinResetMessage extends RedisMessage {

    private final Account account;

    public AccountSkinResetMessage(Account account) {
        super(Constant.REDIS_ACCOUNT_SKIN_RESET_CHANNEL);

        this.account = account;
    }
}
