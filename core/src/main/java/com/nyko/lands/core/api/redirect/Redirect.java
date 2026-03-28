package com.nyko.lands.core.api.redirect;

import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.account.context.objects.route.RouteContext;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class Redirect {

    private final UUID sender, target;
    private final RouteContext route;

    private final long createdAt = System.currentTimeMillis();

    public String getTargetName() {
        Account target = sparta.getAccountData().of(this.target);

        return target != null ? target.getNickname() : "Ninguém";
    }
}
