package com.busted_moments.client.models.territories.war

import com.busted_moments.client.models.territories.GuildList
import com.busted_moments.client.models.territories.GuildType
import com.busted_moments.client.models.territories.Territory
import com.busted_moments.client.framework.events.post
import com.busted_moments.client.models.territories.war.events.WarEvent
import net.essentuan.esl.json.Json
import net.essentuan.esl.model.annotations.Ignored
import net.essentuan.esl.time.duration.Duration
import java.util.Date
import java.util.UUID

class War(
    val territory: Territory
) {
    lateinit var tower: Tower
        internal set
    lateinit var startedAt: Date
        internal set
    lateinit var endedAt: Date
        internal set

    val hasEnded: Boolean
        get() = ::endedAt.isInitialized

    val hasStarted: Boolean
        get() = ::startedAt.isInitialized

    val active: Boolean
        get() = hasStarted && !hasEnded

    fun update(
        stats: Tower.Stats,
        at: Date = Date()
    ) {
        if (!hasStarted) {
            startedAt = at

            val update = Tower.Update(
                at,
                stats,
                stats
            )

            tower = Tower(mutableListOf(update))
            WarEvent.Start(this).post()
            WarEvent.TowerUpdate(this, update).post()
        } else if (active)
            tower.update(this, stats, at)
    }

    data class Results(
        val started: Date,
        val ended: Date,
        val territory: String,
        private val uuid: UUID,
        val initial: Tower.Stats,
        val final: Tower.Stats
    ) : Json.Model {
        @Ignored
        private var _owner: GuildType? = null

        val duration: Duration
            get() = Duration(started, ended)

        val dps: Double
            get() =
                ((initial.ehp - final.ehp) / duration.toSeconds().let { if (it == 0.0) 1.0 else it })

        val owner: GuildType
            get() {
                val owner = _owner

                if (owner != null)
                    return owner
                else {
                    val guild = GuildList[uuid]

                    if (guild != null) {
                        _owner = guild

                        return guild
                    }
                }

                return object : GuildType {
                    override val name: String
                        get() = "Unknown"
                    override val tag: String
                        get() = "----"
                    override val uuid: UUID
                        get() = uuid

                }
            }
    }
}