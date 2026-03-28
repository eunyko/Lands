package com.nyko.lands.arcade.aquatic.arcade.list.solo;

import com.nyko.lands.arcade.aquatic.arcade.Arcade;
import com.nyko.lands.core.arcade.category.ArcadeCategory;
import com.nyko.lands.core.event.IgnoreEvent;

@IgnoreEvent
public class Solo extends Arcade {

    public Solo(String mapsDirectory, Integer minRooms, Integer maxRooms) {
        super(mapsDirectory, minRooms, maxRooms, ArcadeCategory.AQUATIC_SOLO);
    }
}
