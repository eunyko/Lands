package com.nyko.lands.core.bungee.event.list.account;

import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.bungee.event.EventHandler;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.lang.reflect.Field;

@Getter
@RequiredArgsConstructor
public class AccountRefreshEvent extends EventHandler {

    private final Account account;
    private final Field field;

    private final Object old, value;
}
