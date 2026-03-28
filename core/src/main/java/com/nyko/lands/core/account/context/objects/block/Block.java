package com.nyko.lands.core.account.context.objects.block;

import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class Block {

    private final UUID id;

    private final long timestamp = System.currentTimeMillis();

    public String getName() {
        Account account = sparta.getAccountData().of(id);

        return account != null ? account.getNickname() : "...";
    }
}
