package com.nyko.lands.core.member.list.bedwars.objects.metadata.objects.collectible.objects.list.seller.list;

import com.nyko.lands.core.account.context.objects.rank.type.RankType;
import com.nyko.lands.core.api.collectible.rarity.CollectibleRarity;
import com.nyko.lands.core.api.item.Item;
import com.nyko.lands.core.member.list.bedwars.objects.metadata.objects.collectible.objects.list.seller.SellerCollectible;
import org.bukkit.Material;

public class Mirror extends SellerCollectible {

    public Mirror() {
        super(CollectibleRarity.MYTHICAL, "Espelho", Item.of(Material.THIN_GLASS), System.currentTimeMillis());

        setLore("§7As skins serão", "§7uma cópia sua!");
        setRanks(RankType.sparta);
    }
}
