package com.busted_moments.mixin.accessors;

import com.wynntils.models.territories.TerritoryModel;
import com.wynntils.models.territories.TerritoryInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(value = TerritoryModel.class, remap = false)
public interface TerritoryModelAccessor {
    @Accessor()
    Map<String, TerritoryInfo> getTerritoryInfoMap();
}
