package com.nyko.lands.core.account.context.objects.skin;

import com.nyko.lands.core.api.skin.Skin;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SkinMetadata {

    private Skin skin = Skin.empty(), last = Skin.empty();

    private long updatedAt = System.currentTimeMillis();
}
