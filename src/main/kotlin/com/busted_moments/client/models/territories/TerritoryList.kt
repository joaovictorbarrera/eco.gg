package com.busted_moments.client.models.territories

import com.busted_moments.client.models.territories.events.TerritoryEvent
import com.busted_moments.client.framework.events.post
import com.busted_moments.client.framework.wynntils.territoryInfoMap
import com.busted_moments.client.framework.wynntils.territoryRating
import com.busted_moments.client.framework.wynntils.wynntils
import com.busted_moments.client.models.territories.eco.EcoConstants
import com.wynntils.core.components.Models
import com.wynntils.models.territories.TerritoryInfo
import net.essentuan.esl.tuples.numbers.FloatPair
import java.util.Date
import java.util.UUID

object TerritoryList : Territory.List {
    private data class Snapshot(
        val territories: List<Territory>,
        val byName: Map<String, Territory>,
        val timestamp: Date,
    )

    @Volatile
    private var snapshot = Snapshot(emptyList(), emptyMap(), Date(-1))

    override val guilds: Map<UUID, Collection<Territory>>
        get() = snapshot.territories.groupBy { it.owner.uuid }

    override val size: Int
        get() = snapshot.territories.size

    override val timestamp: Date
        get() = snapshot.timestamp

    override fun contains(element: Territory): Boolean {
        val territory = snapshot.byName[element.name] ?: return false
        return territory.acquired == element.acquired && territory.owner.uuid == element.owner.uuid
    }

    override fun containsAll(elements: Collection<Territory>): Boolean =
        elements.all(::contains)

    override fun get(territory: String): Territory? =
        snapshot.byName[territory]

    override fun get(territory: Territory): Territory? =
        snapshot.byName[territory.name]

    override fun isEmpty(): Boolean =
        snapshot.territories.isEmpty()

    override fun iterator(): Iterator<Territory> =
        snapshot.territories.iterator()

    fun refreshFromWynntils() {
        val infos = Models.Territory.territoryInfoMap
        if (infos.isEmpty()) return

        val previous = snapshot
        val territories = infos.values.map(::WynntilsTerritory)
        val next = Snapshot(territories, territories.associateBy { it.name }, Date())
        snapshot = next

        for ((name, now) in next.byName) {
            val before = previous.byName[name] ?: continue
            if (before.acquired != now.acquired || before.owner.uuid != now.owner.uuid) {
                TerritoryEvent.Changed(now, before.owner).post()
            }
        }
    }

    private class WynntilsTerritory(private val info: TerritoryInfo) : Territory {
        override val name: String = info.name

        override val owner = if (info.guildInfo == TerritoryInfo.GuildInfo.NONE) {
            GuildList.NONE
        } else {
            GuildList.fromWynntils(info.guildInfo.name(), info.guildInfo.prefix())
        }

        override val acquired: Date = Date.from(info.acquired)

        override val location: Territory.Location = object : Territory.Location {
            override val start: Territory.Pos = Pos(info.startX, info.startZ)
            override val end: Territory.Pos = Pos(info.endX, info.endZ)
        }

        override val resources: Map<Territory.Resource, Territory.Storage> =
            Territory.Resource.entries.associateWith { resource ->
                val wynntilsResource = resource.wynntils
                val stored = info.getStorage(wynntilsResource)
                val capacity = stored?.max() ?: when (resource) {
                    Territory.Resource.EMERALDS ->
                        if (info.isHeadquarters) EcoConstants.HQ_EMERALD_STORAGE else EcoConstants.NORMAL_EMERALD_STORAGE

                    else ->
                        if (info.isHeadquarters) EcoConstants.HQ_RESOURCE_STORAGE else EcoConstants.NORMAL_RESOURCE_STORAGE
                }
                val generation = info.getGeneration(wynntilsResource) ?: 0

                Storage(generation, stored?.current() ?: 0, capacity)
            }

        override val defense: Territory.Rating = info.defences.territoryRating
        override val treasury: Territory.Rating = info.treasury.territoryRating
        override val hq: Boolean = info.isHeadquarters
        override val connections: Set<String> = info.tradingRoutes.toSet()

        private data class Pos(
            override val x: Int,
            override val z: Int,
        ) : Territory.Pos

        private data class Storage(
            override val base: Int,
            override val stored: Int,
            override val capacity: Int,
        ) : Territory.Storage {
            override val production: Int = base
        }
    }
}

val Territory.center: FloatPair
    get() = FloatPair(
        location.start.x + (location.end.x - location.start.x) / 2f,
        location.start.z + (location.end.z - location.start.z) / 2f,
    )
