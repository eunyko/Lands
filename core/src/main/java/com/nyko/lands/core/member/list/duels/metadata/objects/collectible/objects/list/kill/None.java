package com.nyko.lands.core.member.list.duels.metadata.objects.collectible.objects.list.kill;

import com.nyko.lands.core.api.item.Item;
import com.nyko.lands.core.member.list.duels.metadata.objects.collectible.DuelCollectible;
import com.nyko.lands.core.member.list.duels.metadata.objects.collectible.objects.type.DuelCollectibleType;
import org.bukkit.Material;

public class None extends DuelCollectible {

    public None() {
        super(DuelCollectibleType.EFFECT_KILL, null, "Nenhuma", Item.of(Material.BARRIER), System.currentTimeMillis());
    }
}
