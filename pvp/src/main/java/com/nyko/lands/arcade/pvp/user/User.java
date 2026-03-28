package com.nyko.lands.arcade.pvp.user;

import com.nyko.lands.arcade.pvp.arcade.Arcade;
import com.nyko.lands.arcade.pvp.arcade.arena.Arena;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.arcade.route.join.Join;
import com.nyko.lands.core.bukkit.api.sidebar.Sidebar;
import com.nyko.lands.core.bukkit.user.UserModel;
import com.nyko.lands.core.member.list.pvp.PvPMember;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

@Getter
@Setter
public class User extends UserModel {

    private final PvPMember member;

    private final Arena arena;

    private boolean isProtected = true, launcher;

    public User(PvPMember member, Arena arena, Join join) {
        super(member.getId(), join);

        this.member = member;
        this.arena = arena;
    }

    @Override
    public void handle() {
        Account account = getAccount();

        Player player = account.player();

        if (arena != null) {
            setSidebar(new Sidebar(player, sparta.getServerType().name()));

            arena.join(player);
        }
    }

    public Arcade getArcade() {
        return arena.getArcade();
    }
}
