package com.busted_moments.client.framework.render

import com.busted_moments.client.framework.render.helpers.Context
import com.mojang.blaze3d.vertex.VertexConsumer
import net.essentuan.esl.color.Color
import kotlin.math.ceil
import kotlin.math.floor

fun VertexConsumer.setColor(color: Color): VertexConsumer =
    setColor(color.red, color.green, color.blue, color.alpha)

fun Context.line(
    color: Color,
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float,
    width: Float
) {
    val halfWidth = width / 2.0f
    graphics.fill(
        floor(minOf(x1, x2) - halfWidth).toInt(),
        floor(minOf(y1, y2) - halfWidth).toInt(),
        ceil(maxOf(x1, x2) + halfWidth).toInt(),
        ceil(maxOf(y1, y2) + halfWidth).toInt(),
        color.asInt()
    )
}