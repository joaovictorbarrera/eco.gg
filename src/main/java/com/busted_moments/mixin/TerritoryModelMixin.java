package com.busted_moments.mixin;

import com.busted_moments.client.models.territories.TerritoryList;
import com.wynntils.mc.event.AdvancementUpdateEvent;
import com.wynntils.models.territories.TerritoryModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TerritoryModel.class, remap = false)
public abstract class TerritoryModelMixin {
    @Inject(method = "lambda$updateTerritoryInfoMap$8", at = @At("TAIL"))
    private void ecogg$refreshTerritoryListAfterDownload(CallbackInfo ci) {
        TerritoryList.INSTANCE.refreshFromWynntils();
    }

    @Inject(method = "onAdvancementUpdate", at = @At("TAIL"))
    private void ecogg$refreshTerritoryListAfterAdvancement(
            AdvancementUpdateEvent event,
            CallbackInfo ci
    ) {
        TerritoryList.INSTANCE.refreshFromWynntils();
    }
}
