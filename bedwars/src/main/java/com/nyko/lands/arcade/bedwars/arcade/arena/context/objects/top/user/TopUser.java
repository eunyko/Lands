package com.nyko.lands.arcade.bedwars.arcade.arena.context.objects.top.user;

import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class TopUser {

    private final UUID id;
    private int value;

    public Account getAccount() {
        return sparta.getAccountData().of(id);
    }
}
