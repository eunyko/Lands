package com.nyko.lands.arcade.duels.user.factory.list;

import com.nyko.lands.core.arcade.route.join.Join;
import com.nyko.lands.core.member.list.duels.DuelMember;
import com.nyko.lands.arcade.duels.arcade.arena.Arena;
import com.nyko.lands.arcade.duels.user.User;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BoxingUser extends User {

    private int hits = 0;

    public BoxingUser(DuelMember member, Arena arena, Join join) {
        super(member, arena, join);
    }

    public boolean itWon() {
        return hits >= 100;
    }
}
