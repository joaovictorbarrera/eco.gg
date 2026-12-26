package com.busted_moments.client.framework.wynntils

import com.busted_moments.mixin.accessors.TerritoryModelAccessor
import com.busted_moments.client.models.territories.Territory
import com.wynntils.core.components.Managers
import com.wynntils.models.territories.TerritoryModel
import com.wynntils.models.territories.TerritoryInfo
import com.wynntils.models.territories.type.GuildResource
import com.wynntils.models.territories.type.GuildResourceValues
import com.wynntils.utils.colors.CustomColor
import com.wynntils.utils.mc.McUtils.mc
import net.essentuan.esl.color.Color
import net.minecraft.client.Minecraft
import net.minecraft.core.RegistryAccess
import net.minecraft.core.registries.BuiltInRegistries

val CustomColor.esl: Color
    get() = this as Color

val Color.wynntils: CustomColor
    get() {
        if (this is CustomColor)
            return this

        return CustomColor(red, green, blue, alpha)
    }

val Territory.Resource.wynntils: GuildResource
    get() = when(this) {
        Territory.Resource.EMERALDS -> GuildResource.EMERALD
        Territory.Resource.ORE -> GuildResource.ORE
        Territory.Resource.WOOD -> GuildResource.WOOD
        Territory.Resource.FISH -> GuildResource.FISH
        Territory.Resource.CROP -> GuildResource.CROP
    }

val GuildResource.territoryResource: Territory.Resource
    get() = when(this) {
        GuildResource.EMERALD -> Territory.Resource.EMERALDS
        GuildResource.ORE -> Territory.Resource.ORE
        GuildResource.WOOD -> Territory.Resource.WOOD
        GuildResource.FISH -> Territory.Resource.FISH
        GuildResource.CROP -> Territory.Resource.CROP
    }

val Territory.Rating.wynntils: GuildResourceValues
    get() = when(this) {
        Territory.Rating.VERY_LOW -> GuildResourceValues.VERY_LOW
        Territory.Rating.LOW -> GuildResourceValues.LOW
        Territory.Rating.MEDIUM -> GuildResourceValues.MEDIUM
        Territory.Rating.HIGH -> GuildResourceValues.HIGH
        Territory.Rating.VERY_HIGH -> GuildResourceValues.VERY_HIGH
    }

val Territory.Rating.defenseColor: Color
    get() = Color(wynntils.defenceColor.color!!, alpha = false)

val Territory.Rating.treasuryColor: Color
    get() = Color(wynntils.treasuryColor.color!!, alpha = false)

val GuildResourceValues.territoryRating: Territory.Rating
    get() = when(this) {
        GuildResourceValues.NONE, GuildResourceValues.VERY_LOW -> Territory.Rating.VERY_LOW
        GuildResourceValues.LOW -> Territory.Rating.LOW
        GuildResourceValues.MEDIUM -> Territory.Rating.MEDIUM
        GuildResourceValues.HIGH -> Territory.Rating.HIGH
        GuildResourceValues.VERY_HIGH -> Territory.Rating.VERY_HIGH
    }

val TerritoryModel.territoryInfoMap: MutableMap<String, TerritoryInfo>
    get() = (this as TerritoryModelAccessor).territoryInfoMap

val Minecraft.registry: RegistryAccess
    get() = mc().level?.registryAccess() ?: RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)

object Ticks {
    fun schedule(ticks: Int = 0, block: Runnable) =
        Managers.TickScheduler.scheduleLater(block, ticks)
}
