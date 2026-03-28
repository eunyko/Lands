package com.nyko.lands.core.bukkit.server;

import com.nyko.lands.core.backend.data.list.server.ServerData;
import org.bukkit.Bukkit;

public class BukkitServer extends ServerData {

    @Override
    public int getPort() {
        return Bukkit.getPort();
    }
}
