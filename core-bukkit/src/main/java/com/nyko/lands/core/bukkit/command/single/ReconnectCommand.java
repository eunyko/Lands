package com.nyko.lands.core.bukkit.command.single;

import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.api.reconnect.Reconnect;
import com.nyko.lands.core.backend.database.redis.message.types.route.arcade.ArenaSearchMessage;
import com.nyko.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.nyko.lands.core.command.CommandInheritor;
import com.nyko.lands.core.command.annotation.Command;

public class ReconnectCommand implements CommandInheritor {

    @Command(name = "reconectar", aliases = {"retornar", "reconnect"})
    public void reconnect(BukkitCommandContext context) {
        Account account = context.getAccount();

        Reconnect reconnect = sparta.getReconnectData().of(account.getId());

        if (reconnect == null) {
            account.send("§cNão há jogos em andamento.");
            return;
        }

        new ArenaSearchMessage(account.getId(), reconnect.getRoute()).send();
    }
}
