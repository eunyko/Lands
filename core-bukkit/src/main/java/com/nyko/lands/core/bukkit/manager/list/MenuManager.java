package com.nyko.lands.core.bukkit.manager.list;

import com.nyko.lands.core.bukkit.api.menu.Menu;
import com.nyko.lands.core.controller.Controller;

import java.util.UUID;

public class MenuManager extends Controller<UUID, Menu> {

    @Override
    public void save(Menu menu) {
        getCache().put(menu.getPlayer().getUniqueId(), menu);
    }
}
