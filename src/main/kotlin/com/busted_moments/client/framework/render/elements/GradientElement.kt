@file:OptIn(ExperimentalTypeInference::class)

package com.busted_moments.client.framework.render.elements

import com.busted_moments.client.framework.render.Renderer
import com.busted_moments.client.framework.render.helpers.Context
import net.essentuan.esl.color.Color
import kotlin.experimental.ExperimentalTypeInference


abstract class  GradientElement<CTX : Context> : RectElement<CTX>() {
    lateinit var from: Color
    lateinit var to: Color

    override fun draw(ctx: CTX): Boolean {
        ctx.graphics.fillGradient(
            x.toInt(),
            y.toInt(),
            (x + width).toInt(),
            (y + height).toInt(),
            from.asInt(),
            to.asInt()
        )

        return true
    }
}

@OverloadResolutionByLambdaReturnType
inline fun <CTX : Context> Renderer<CTX>.gradient(
    crossinline block: GradientElement<CTX>.(CTX) -> Boolean
) {
    if (first)
        this += object : GradientElement<CTX>() {
            override fun compute(ctx: CTX): Boolean = block(ctx)
        }
}

@JvmName("gradientUnit")
inline fun <CTX : Context> Renderer<CTX>.gradient(
    crossinline block: GradientElement<CTX>.(CTX) -> Unit
) {
    if (first)
        this += object : GradientElement<CTX>() {
            override fun compute(ctx: CTX): Boolean {
                block(ctx)

                return true
            }
        }
}