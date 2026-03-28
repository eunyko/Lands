package com.nyko.lands.arcade.bedwars.structure.generator.objects.type.ore.list;

import com.nyko.lands.arcade.bedwars.arcade.arena.Arena;
import com.nyko.lands.arcade.bedwars.structure.generator.objects.type.ore.OreGenerator;
import com.nyko.lands.core.member.list.bedwars.objects.enums.BedOre;

public class EmeraldGenerator extends OreGenerator {

    public EmeraldGenerator(int id, Arena arena) {
        super(id, arena, BedOre.EMERALD, 60);

        setMaxStackSize(2);
    }

    @Override
    public void spawn() {
        drop(getArena(), getLocation());
    }
}
