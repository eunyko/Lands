package com.nyko.lands.core.member.list.bedwars.objects.metadata.objects.collectible.objects.list.kill;

import com.nyko.lands.core.api.item.Item;
import com.nyko.lands.core.member.list.bedwars.objects.metadata.objects.collectible.BedCollectible;
import com.nyko.lands.core.member.list.bedwars.objects.metadata.objects.collectible.objects.type.BedCollectibleType;
import org.bukkit.Material;

public class Random extends BedCollectible {

    public Random() {
        super(BedCollectibleType.FINAL_KILL, null, "Aleatório", Item.of(Material.NAME_TAG), System.currentTimeMillis());

        setLore("§7Selecione um colecionável", "§7aleatório que você possui.");
    }
}
