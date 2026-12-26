package com.busted_moments.client.features.war

import com.busted_moments.client.features.war.WarCommon.toWarString
import com.busted_moments.client.framework.config.annotations.Category
import com.busted_moments.client.framework.events.Subscribe
import com.busted_moments.client.framework.features.Feature
import com.busted_moments.client.framework.features.Replaces
import com.busted_moments.client.framework.text.Text
import com.busted_moments.client.framework.text.Text.send
import com.busted_moments.client.framework.util.Numbers.escapeCommas
import com.busted_moments.client.framework.util.Numbers.toCommaString
import com.busted_moments.client.models.territories.war.Tower
import com.wynntils.features.overlays.TowerStatsFeature
import com.wynntils.models.war.event.GuildWarEvent
import com.wynntils.models.war.type.WarTowerState
import net.essentuan.esl.time.duration.seconds
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.HoverEvent

@Category("War")
@Replaces(TowerStatsFeature::class)
object PrintWarStatsFeature : Feature() {
    @Subscribe
    private fun GuildWarEvent.Ended.on() {
        val info = warBattleInfo
        val initial = info.initialState.toStats()
        val final = info.currentState.toStats()
        val timeInWar = info.totalLengthSeconds.seconds.toWarString()
        val dps = info.getDps(Long.MAX_VALUE).toCommaString().escapeCommas()
        val didDamage = initial != final

        Text {
            +"Time in War: ".lightPurple
                .onClick(ClickEvent.Action.COPY_TO_CLIPBOARD, timeInWar)
                .onHover(HoverEvent.Action.SHOW_TEXT, Text.component("Click to copy war duration"))
            +timeInWar.aqua

            newLine()

            +"Average DPS: ".reset.lightPurple
                .onClick(ClickEvent.Action.COPY_TO_CLIPBOARD, dps)
                .onHover(HoverEvent.Action.SHOW_TEXT, Text.component("Click to copy DPS"))
            +dps.aqua

            newLine()

            +"${if (didDamage) "Initial " else ""}Tower Stats: ".reset.lightPurple
                .onClick(
                    ClickEvent.Action.COPY_TO_CLIPBOARD,
                    Text { initial.appendTo(this) }.stringWithoutFormatting
                )
                .onHover(
                    HoverEvent.Action.SHOW_TEXT,
                    Text.component("Click to copy ${if (didDamage) "initial " else ""}tower stats")
                )

            initial.appendTo(this)

            if (didDamage) {
                newLine()

                +"Final Tower Stats: ".reset.lightPurple
                    .onClick(
                        ClickEvent.Action.COPY_TO_CLIPBOARD,
                        Text { final.appendTo(this) }.stringWithoutFormatting
                    )
                    .onHover(
                        HoverEvent.Action.SHOW_TEXT,
                        Text.component("Click to copy final tower stats")
                    )

                final.appendTo(this)
            }
        }.send()
    }

    private fun WarTowerState.toStats(): Tower.Stats =
        Tower.Stats(
            health,
            defense.toFloat(),
            damage.low(),
            damage.high(),
            attackSpeed.toFloat()
        )
}