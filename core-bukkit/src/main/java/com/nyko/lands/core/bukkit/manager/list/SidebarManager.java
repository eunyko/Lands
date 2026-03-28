package com.nyko.lands.core.bukkit.manager.list;

import com.nyko.lands.core.bukkit.api.sidebar.Sidebar;
import com.nyko.lands.core.controller.Controller;
import org.bukkit.entity.Player;

public class SidebarManager extends Controller<Player, Sidebar> {

    @Override
    public void save(Sidebar sidebar) {
        getCache().put(sidebar.getOwner(), sidebar);
    }
}
