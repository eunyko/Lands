package com.nyko.lands.core.bukkit.event.type.account;

import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.account.context.objects.tag.prefix.TagPrefix;
import com.nyko.lands.core.bukkit.event.EventHandler;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AccountPrefixTypeEvent extends EventHandler {

    private final Account account;
    private final TagPrefix prefix;
}
