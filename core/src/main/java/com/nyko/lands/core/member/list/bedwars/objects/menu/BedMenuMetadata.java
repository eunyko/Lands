package com.nyko.lands.core.member.list.bedwars.objects.menu;

import com.nyko.lands.core.arcade.category.ArcadeCategory;
import com.nyko.lands.core.member.context.menu.MenuMetadata;
import com.nyko.lands.core.member.list.bedwars.objects.menu.item.BedItem;
import com.nyko.lands.core.member.list.bedwars.objects.menu.type.BedMenuType;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class BedMenuMetadata extends MenuMetadata {

    private final BedMenuType type;

    private final List<BedItem> itemList = new ArrayList<>();

    public BedMenuMetadata(BedMenuType type) {
        super(ArcadeCategory.NONE, "...");

        this.type = type;
    }

    public boolean hasItem(String name) {
        return itemList.stream().anyMatch(item -> item.getName().equalsIgnoreCase(name));
    }
}
