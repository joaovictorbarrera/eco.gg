package com.busted_moments.client.features.war

import com.busted_moments.client.framework.config.Storage
import com.busted_moments.client.framework.config.annotations.Category
import com.busted_moments.client.framework.config.annotations.Floating
import com.busted_moments.client.framework.config.annotations.Tooltip
import com.busted_moments.client.framework.config.entries.value.Value
import com.busted_moments.client.framework.events.Subscribe
import com.wynntils.core.components.Managers
import com.wynntils.features.embellishments.WarHornFeature as WynntilsWarHornFeature
import com.wynntils.features.overlays.TerritoryAttackTimerOverlayFeature as WynntilsAttackTimerOverlayFeature
import com.wynntils.mc.event.ConnectionEvent.ConnectedEvent
import net.essentuan.esl.time.TimeUnit
import net.essentuan.esl.time.duration.Duration
import net.essentuan.esl.time.duration.FormatFlag


@Category("War")
object WarCommon : Storage {
    @Floating
    @Value("Show seconds")
    @Tooltip(["Shows seconds instead of a formatted time (1m 43s)"])
    private var useSeconds: Boolean = false

    fun Duration.toWarString(): String = when {
        isForever -> "--"
        useSeconds -> {
            val seconds = toSeconds().toInt()

            "$seconds second${if (seconds == 1) "" else "s"}"
        }
        else -> print(FormatFlag.COMPACT, TimeUnit.SECONDS)
    }

    @Subscribe
    private fun ConnectedEvent.disableRemovedWarFeatures() {
        Managers.Feature.getFeatureInstance(WynntilsWarHornFeature::class.java).run {
            setUserEnabled(false)
            userEnabled.setValue(false)
        }

        Managers.Feature.getFeatureInstance(WynntilsAttackTimerOverlayFeature::class.java).run {
            setUserEnabled(false)
            userEnabled.setValue(false)
        }
    }
}