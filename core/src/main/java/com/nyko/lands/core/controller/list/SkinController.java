package com.nyko.lands.core.controller.list;

import com.nyko.lands.core.sparta;
import com.nyko.lands.core.api.skin.Skin;
import com.nyko.lands.core.api.skin.objects.SkinType;
import com.mojang.authlib.properties.Property;

import java.util.UUID;
import java.util.logging.Level;

public class SkinController {

    public static Skin getSkin(UUID id, String displayName, SkinType type) {
        try {
            Property property = sparta.MOJANG_API.getTextures(id);

            return new Skin(type, id, displayName, property.getValue(), property.getSignature());
        } catch (Exception e) {
            sparta.getLogger().log(Level.SEVERE, "Não foi possível carregar a skin " + id, e);
            return null;
        }
    }
}
