package com.nyko.lands.core.bungee.command.single;

import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.account.context.objects.rank.type.RankType;
import com.nyko.lands.core.account.context.objects.route.RouteContext;
import com.nyko.lands.core.api.redirect.Redirect;
import com.nyko.lands.core.arcade.route.join.Join;
import com.nyko.lands.core.bungee.command.structure.BungeeCommandContext;
import com.nyko.lands.core.command.CommandInheritor;
import com.nyko.lands.core.command.annotation.Command;
import com.nyko.lands.core.command.annotation.Completer;
import com.nyko.lands.core.server.type.ServerType;

import java.util.List;

public class GoCommand implements CommandInheritor {

    @Completer(name = "go", rank = RankType.TRIAL)
    public List<String> goCompleter(BungeeCommandContext context) {
        return getPlayerNames(context);
    }

    @Command(name = "go", rank = RankType.TRIAL)
    public void go(BungeeCommandContext context) {
        Account account = context.getAccount();

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getLabel() + " (jogador).");
            return;
        }

        Account target = context.getAccount(args[0]);

        if (target == null || !target.isOnline() || target.inServer(ServerType.AUTH)) {
            account.send(TARGET_NOT_FOUND);
            return;
        }

        if (account.equals(target)) {
            account.send(SAME_PLAYER);
            return;
        }

        if (target.inServer(account.getServerType())) {
            account.send("§cVocê já está no servidor de " + target.getNickname() + ".");
            return;
        }

        /* Redirecionar jogador */
        RouteContext route = RouteContext.copy(account.getId(), target.getRoute());

        if (route.isValidArcade())
            route.getArcade().setJoin(Join.VANISH);

        sparta.getRedirectData().save(new Redirect(account.getId(), target.getId(), route));

        account.redirect(route);
    }
}
