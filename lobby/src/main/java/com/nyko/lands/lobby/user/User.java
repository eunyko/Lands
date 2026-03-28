package com.nyko.lands.lobby.user;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.arcade.route.join.Join;
import com.nyko.lands.core.bukkit.api.sidebar.Sidebar;
import com.nyko.lands.core.bukkit.user.UserModel;
import com.nyko.lands.core.member.Member;
import com.nyko.lands.lobby.Lobby;
import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
public class User extends UserModel {

    public User(UUID id) {
        super(id, Join.PLAYER);
    }

    @Override
    public void handle() {
        Player player = getAccount().player();

        if (player != null) {
            setSidebar(new Sidebar(player, Constant.SERVER_TITLE));

            Lobby.getLoader().getArchitect().join(player);
        }
    }

    public <T extends Member> T getMember(Class<T> generic) {
        return sparta.getMemberController().of(getAccount().getId(), generic);
    }
}
