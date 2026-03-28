package com.nyko.lands.core.api.collectible.operator.list;

import com.nyko.lands.core.api.collectible.Collectible;
import com.nyko.lands.core.api.collectible.CollectibleCategory;
import com.nyko.lands.core.api.collectible.nms.module.companion.CompanionEntities;
import com.nyko.lands.core.api.collectible.nms.module.companion.CompanionEntity;
import com.nyko.lands.core.api.collectible.operator.CollectibleOperator;
import com.nyko.lands.core.api.collectible.type.companion.CompanionCollectible;
import org.bukkit.entity.Player;

public class CompanionOperator extends CollectibleOperator {

    private CompanionEntity entity;

    public CompanionOperator(Player host, CompanionCollectible companion) {
        super(host, CollectibleCategory.COMPANION);

        this.handle(companion);
    }

    @Override
    public void handle(Collectible collectible) {
        CompanionCollectible companion = (CompanionCollectible) collectible;

        setCollectible(companion);

        this.entity = CompanionEntities.createForType(companion.getClass(), this);
    }

    @Override
    public void cancel() {
        if (entity != null)
            entity.kill();

        this.entity = null;
    }

    public boolean update() {
        if (getHost() == null || !getHost().isOnline()) {
            cancel();
            return false;
        }

        return true;
    }
}
