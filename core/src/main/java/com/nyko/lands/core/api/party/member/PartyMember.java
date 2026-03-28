package com.nyko.lands.core.api.party.member;

import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@RequiredArgsConstructor
public class PartyMember {

    private final UUID id;

    private final long joinedAt = System.currentTimeMillis();

    private long expiresAt = -1L;

    public Account getAccount() {
        return sparta.getAccountData().of(id);
    }

    public boolean hasExpired() {
        return expiresAt > -1L && expiresAt <= System.currentTimeMillis();
    }
}
