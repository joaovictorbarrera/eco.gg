package com.busted_moments.client.models.territories.timers

import com.busted_moments.client.models.territories.Territory
import net.essentuan.esl.time.duration.Duration
import net.essentuan.esl.time.extensions.timeUntil
import java.util.Date

data class AttackTimer(
    val territory: String,
    val endsAt: Date,
    val defense: Territory.Rating,
    val trusted: Boolean,
) {
    var isOwned: Boolean = false

    val remaining: Duration
        get() = endsAt.timeUntil()

    val completed: Boolean
        get() = System.currentTimeMillis() > endsAt.time
}
