package com.busted_moments.client.models.territories

import java.util.UUID
import kotlin.text.Charsets.UTF_8

object GuildList : Iterable<GuildType> {
    private val currentGuilds: List<GuildType>
        get() = TerritoryList
            .asSequence()
            .map { it.owner }
            .filter { it.uuid != NONE.uuid }
            .distinctBy { it.uuid }
            .toList()

    operator fun get(uuid: UUID): GuildType? =
        currentGuilds.firstOrNull { it.uuid == uuid }

    fun fromWynntils(name: String, tag: String): GuildType =
        if (name.isBlank() || tag.isBlank())
            NONE
        else
            WynntilsGuildType(
                UUID.nameUUIDFromBytes("wynntils-guild:$name".toByteArray(UTF_8)),
                name,
                tag
            )

    override fun iterator(): Iterator<GuildType> =
        currentGuilds.iterator()

    val NONE: GuildType = object : GuildType {
        override val name: String = "Nobody"
        override val tag: String = "NONE"
        override val uuid: UUID = UUID(0L, 0L)
    }

    private data class WynntilsGuildType(
        override val uuid: UUID,
        override val name: String,
        override val tag: String,
    ) : GuildType
}
