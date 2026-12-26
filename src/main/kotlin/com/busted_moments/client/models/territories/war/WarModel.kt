package com.busted_moments.client.models.territories.war

import com.busted_moments.client.framework.config.Storage
import com.busted_moments.client.framework.config.account
import com.busted_moments.client.framework.config.annotations.Category
import com.busted_moments.client.framework.config.annotations.File
import com.busted_moments.client.framework.config.annotations.Persistent
import com.busted_moments.client.framework.events.Subscribe
import com.busted_moments.client.framework.events.post
import com.busted_moments.client.models.territories.TerritoryList
import com.busted_moments.client.models.territories.TerritoryModel
import com.busted_moments.client.models.territories.war.events.WarEvent
import com.wynntils.core.components.Models
import com.wynntils.mc.event.TickEvent
import com.wynntils.models.war.event.GuildWarEvent
import com.wynntils.models.war.type.WarBattleInfo
import com.wynntils.models.war.type.WarTowerState
import net.neoforged.bus.api.EventPriority
import java.util.Date

@File("{uuid}")
@Category("War")
object WarModel : Storage, Iterable<War.Results> {
    @Persistent
    private var wars: MutableList<War.Results> by account { mutableListOf() }

    var current: War? = null
        private set

    @Subscribe
    private fun GuildWarEvent.Started.on() {
        start(warBattleInfo)
    }

    @Subscribe
    private fun TickEvent.on() {
        val info = Models.GuildWarTower.warBattleInfo.orElse(null) ?: return
        val war = start(info) ?: return
        val state = info.currentState
        war.update(state.toStats(), Date(state.timestamp))
    }

    @Subscribe
    private fun GuildWarEvent.Ended.on() {
        val info = warBattleInfo
        val war = start(info) ?: return
        val state = info.currentState
        war.update(state.toStats(), Date(state.timestamp))
        WarEvent.End(war, WarEvent.End.Cause.WYNNTILS_END).post()

        if (current === war)
            current = null
    }

    @Subscribe(priority = EventPriority.LOWEST)
    private fun WarEvent.End.on() {
        if (current !== war || war.hasEnded)
            return

        war.endedAt = Date()

        if (war.hasStarted)
            synchronized(wars) {
                wars += War.Results(
                    war.startedAt,
                    war.endedAt,
                    war.territory.name,
                    war.territory.owner.uuid,
                    war.tower.initial,
                    war.tower.stats
                )
            }
    }

    private fun start(info: WarBattleInfo): War? {
        val existing = current
        if (existing?.territory?.name == info.territory)
            return existing

        val territory = TerritoryList[info.territory]
            ?: TerritoryModel.inside?.takeIf { it.name == info.territory }
            ?: return null

        existing?.takeIf { it.active }?.let {
            WarEvent.End(it, WarEvent.End.Cause.WYNNTILS_END).post()
        }

        return War(territory, Date(info.initialState.timestamp)).also { war ->
            current = war
            WarEvent.Enter(war).post()
            val state = info.initialState
            war.update(state.toStats(), Date(state.timestamp))
        }
    }

    private fun WarTowerState.toStats(): Tower.Stats =
        Tower.Stats(
            health,
            defense.toFloat(),
            damage.low(),
            damage.high(),
            attackSpeed.toFloat()
        )

    override fun iterator(): Iterator<War.Results> =
        synchronized(wars) { wars.toList() }.iterator()
}
