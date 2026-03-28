package com.nyko.lands.arcade.bedwars.structure.generator.objects.type.ore.list;

import com.nyko.lands.arcade.bedwars.arcade.arena.Arena;
import com.nyko.lands.arcade.bedwars.structure.generator.objects.type.ore.OreGenerator;
import com.nyko.lands.core.member.list.bedwars.objects.enums.BedOre;

public class DiamondGenerator extends OreGenerator {

    public DiamondGenerator(int id, Arena arena) {
        super(id, arena, BedOre.DIAMOND, 30);

        setMaxStackSize(4);
    }

    @Override
    public void spawn() {
        drop(getArena(), getLocation());
    }
}
