package com.nyko.lands.arcade.duels.listener;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.context.objects.route.RouteContext;
import com.nyko.lands.core.arcade.route.ArcadeRouteContext;
import com.nyko.lands.core.backend.data.list.server.RouteData;
import com.nyko.lands.core.bukkit.BukkitCore;
import com.nyko.lands.core.member.list.duels.DuelMember;
import com.nyko.lands.arcade.duels.arcade.Arcade;
import com.nyko.lands.arcade.duels.arcade.arena.Arena;
import com.nyko.lands.arcade.duels.user.User;
import com.nyko.lands.arcade.duels.user.factory.UserFactory;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;

import java.util.UUID;

public class SearchListener implements Listener {

    private final RouteData routeData;

    public SearchListener() {
        this.routeData = sparta.getRouteData();
    }

    @EventHandler
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult().equals(AsyncPlayerPreLoginEvent.Result.ALLOWED)) {

            UUID id = event.getUniqueId();

            // Buscando dados da rota
            RouteContext route = routeData.read(id);

            if (route == null || !route.isValidArcade()) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.INVALID_ROUTE_MESSAGE);
                return;
            }

            routeData.delete(id);

            ArcadeRouteContext arcadeRoute = route.getArcade();

            Arcade arcade = (Arcade) BukkitCore.getManager().getArcade().read(arcadeRoute.getArcade());

            if (arcade == null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.ARCADE_NOT_FOUND_MESSAGE);
                return;
            }

            Arena arena = (Arena) arcade.getRoom(arcadeRoute);

            if (arena == null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.NO_ROOM_AVAILABLE_MESSAGE);
                return;
            }

            // Carregando dados da conta Arcade
            DuelMember member = sparta.getDuelsData().of(id, true);

            if (member == null) {
                member = sparta.getDuelsData().save(new DuelMember(id, event.getName()));

                if (member == null) {
                    event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.ACCOUNT_LOAD_FAILED_MESSAGE  + " (Ex0002)");
                    return;
                }
            }

            sparta.getMemberController().save(member);
            sparta.getDuelsData().cancelExpiration(id);

            // Instanciando usuário customizado
            UserFactory.create(arcade, member, arena, arcadeRoute.getJoin());
        }
    }

    @EventHandler
    public void onLogin(PlayerLoginEvent event) {
        User user = (User) User.of(event.getPlayer().getUniqueId());

        if (user == null)
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, Constant.ACCOUNT_LOAD_FAILED_MESSAGE + " (Ex0003)");
    }

    @EventHandler
    public void join(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user != null)
            user.handle();
    }

    @EventHandler
    public void quit(PlayerQuitEvent event) {
        exit(event.getPlayer());
    }

    @EventHandler
    public void kick(PlayerKickEvent event) {
        exit(event.getPlayer());
    }

    protected void exit(Player player) {
        User user = (User) User.of(player.getUniqueId());

        if (user != null)
            user.getArena().quit(player);

        sparta.getDuelsData().startExpiration(player.getUniqueId());
        sparta.getMemberController().remove(player.getUniqueId(), DuelMember.class);
    }
}
