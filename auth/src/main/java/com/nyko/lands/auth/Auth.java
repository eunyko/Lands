package com.nyko.lands.auth;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.bukkit.BukkitCore;
import com.nyko.lands.core.bukkit.api.option.ServerOptions;
import com.nyko.lands.core.bukkit.command.structure.BukkitCommandHandler;
import com.nyko.lands.core.bukkit.listener.handler.ListenerHandler;
import com.nyko.lands.core.server.type.ServerType;

public class Auth extends BukkitCore {

    @Override
    public void onLoad() {
        super.onLoad();

        getLogger().info("Iniciando Auth...");

        sparta.setServerType(ServerType.AUTH);

        ServerOptions.DEFAULT_CHAT = false;
        ServerOptions.CHAT_ENABLED = false;
    }

    @Override
    public void onEnable() {
        super.onEnable();

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".auth.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".auth");

        getLogger().info("Auth iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        super.onDisable();

        getLogger().info("Auth desligado com sucesso.");
    }
}
