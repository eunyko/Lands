package com.nyko.lands.lobby;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.bukkit.BukkitCore;
import com.nyko.lands.core.bukkit.api.option.ServerOptions;
import com.nyko.lands.core.bukkit.command.structure.BukkitCommandHandler;
import com.nyko.lands.core.bukkit.listener.handler.ListenerHandler;
import com.nyko.lands.lobby.architect.loader.ArchitectLoader;
import lombok.Getter;
import org.bukkit.Bukkit;

public class Lobby extends BukkitCore {

    @Getter
    private static ArchitectLoader loader;

    @Override
    public void onLoad() {
        super.onLoad();

        loader = new ArchitectLoader(this);

        getLogger().info("Iniciando Lobby...");

        sparta.setServerType(loader.getArchitect().getServer());

        ServerOptions.SPAWN_CREATURES = true;
        ServerOptions.DEFAULT_CHAT = false;
    }

    @Override
    public void onEnable() {
        super.onEnable();

        if (loader.getArchitect() == null) {
            getLogger().severe("Não foi possível carregar as configurações...");

            Bukkit.shutdown();
        } else
            loader.getArchitect().load();

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".lobby.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".lobby");

        getLogger().info("Lobby iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        super.onDisable();

        loader.getArchitect().unload();

        getLogger().info("Lobby encerrado com sucesso.");
    }
}
