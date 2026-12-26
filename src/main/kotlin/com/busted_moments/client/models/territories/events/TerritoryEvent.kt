package com.busted_moments.client.models.territories.events

import com.busted_moments.client.models.territories.GuildType
import com.busted_moments.client.models.territories.Territory
import net.neoforged.bus.api.Event

abstract class TerritoryEvent(val territory: Territory) : Event() {
    class Changed(
        territory: Territory,
        val before: GuildType,
    ) : TerritoryEvent(territory)
}