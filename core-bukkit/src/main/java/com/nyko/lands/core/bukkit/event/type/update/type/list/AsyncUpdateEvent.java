package com.nyko.lands.core.bukkit.event.type.update.type.list;

import com.nyko.lands.core.bukkit.event.type.update.UpdateEvent;
import com.nyko.lands.core.bukkit.event.type.update.type.UpdateType;

public class AsyncUpdateEvent extends UpdateEvent {
    public AsyncUpdateEvent(UpdateType type, long ticks) {
        super(type, ticks);
    }
}
