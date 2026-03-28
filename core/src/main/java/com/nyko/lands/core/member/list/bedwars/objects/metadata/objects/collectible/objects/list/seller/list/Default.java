package com.nyko.lands.core.member.list.bedwars.objects.metadata.objects.collectible.objects.list.seller.list;

import com.nyko.lands.core.api.collectible.rarity.CollectibleRarity;
import com.nyko.lands.core.member.list.bedwars.objects.enums.BedSkin;
import com.nyko.lands.core.member.list.bedwars.objects.metadata.objects.collectible.objects.list.seller.SellerCollectible;

public class Default extends SellerCollectible {

    public Default() {
        super(CollectibleRarity.COMUM, "Padrão", System.currentTimeMillis());

        setValue(BedSkin.RED.getValue());
        setSignature(BedSkin.RED.getSignature());
    }
}
