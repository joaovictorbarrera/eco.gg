package com.busted_moments.client.framework.render.builder

import com.busted_moments.client.framework.render.Vec3f
import com.busted_moments.client.framework.render.helpers.Context
import com.busted_moments.client.framework.wynntils.esl
import com.mojang.blaze3d.vertex.ByteBufferBuilder
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.wynntils.utils.colors.CommonColors
import net.essentuan.esl.color.Color
import net.essentuan.esl.tuples.numbers.FloatPair
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.rendertype.RenderTypes
import java.io.Closeable

interface UploadScope : Closeable {
    val pose: PoseStack

    fun with(type: RenderType): VertexBuilder

    fun endBatch()

    companion object {
        fun begin(stack: PoseStack, buffer: MultiBufferSource.BufferSource): UploadScope {
            UploadScopeImpl.begin(buffer, stack)

            return UploadScopeImpl
        }
    }
}

inline fun upload(
    buffer: MultiBufferSource.BufferSource,
    stack: PoseStack = PoseStack(),
    block: context(UploadScope) () -> Unit
) {
    UploadScope.begin(stack, buffer).use(block)
}

inline fun upload(ctx: Context, block: context(UploadScope) () -> Unit) {
    UploadScope.begin(ctx.pose, ctx.buffer).use(block)
}


inline fun upload(size: Int, stack: PoseStack = PoseStack(), block: context(UploadScope) () -> Unit) {
    val builder = ByteBufferBuilder(size)
    val buffer = MultiBufferSource.immediate(builder)
    val scope = UploadScope.begin(stack, buffer)

    try {
        block(scope)
    } finally {
        buffer.endBatch()
        builder.close()

        scope.close()
    }
}

context(UploadScope)
inline fun with(type: RenderType, block: context(VertexBuilder) () -> Unit) {
    val builder = with(type)

    try {
        block(builder)
    } finally {
        builder.end()
    }
}

context(UploadScope)
inline fun quad(crossinline block: context(VertexBuilder) () -> Unit) =
    with(RenderTypes.debugQuads(), block)

context(UploadScope)
inline fun batch(block: context(UploadScope) () -> Unit) {
    try {
        block(this@UploadScope)
    } finally {
        endBatch()
    }
}

private object UploadScopeImpl : UploadScope {
    private var buffer: MultiBufferSource.BufferSource? = null
    private var stack: PoseStack? = null

    override val pose: PoseStack
        get() = stack!!

    fun begin(buffer: MultiBufferSource.BufferSource, stack: PoseStack) {
        require(this.buffer == null) {
            "DrawContext\$close must be called before this context can be used again!"
        }

        this.buffer = buffer
        this.stack = stack
    }

    override fun with(type: RenderType): VertexBuilder {
        require(this.buffer != null) {
            "DrawContext\$begin must be called before this context can be used!"
        }

        VertexBuilderImpl.begin(buffer!!.getBuffer(type), stack!!)
        return VertexBuilderImpl
    }

    override fun endBatch() {
        buffer?.endBatch()
    }

    override fun close() {
        buffer = null
        stack = null
    }

    object VertexBuilderImpl : VertexBuilder {
        override var color: Color = Defaults.color
        override var uv: FloatPair = Defaults.uv
        override var normal: Vec3f = Defaults.normal

        var consumer: VertexConsumer? = null
        var stack: PoseStack? = null

        fun begin(builder: VertexConsumer, stack: PoseStack) {
            this.consumer = builder
            this.stack = stack

        }

        override fun begin(pos: Vec3f): Vertex {
            VertexImpl.begin(pos, color, uv, normal)

            return VertexImpl
        }

        fun upload(vertex: Vertex) {
            consumer?.addVertex(stack!!.last(), vertex.pos)
            consumer?.setColor(vertex.color.red, vertex.color.green, vertex.color.blue, vertex.color.alpha)
            consumer?.setUv(vertex.uv.first, vertex.uv.second)

            if (vertex.normal !== Defaults.normal)
                consumer?.setNormal(vertex.normal.x, vertex.normal.y, vertex.normal.z)
        }

        override fun end() {
            color = Defaults.color
            uv = Defaults.uv
            normal = Defaults.normal

        }
    }

    object VertexImpl : Vertex {
        override var pos: Vec3f = Defaults.pos

        override var color: Color = Defaults.color
        override var uv: FloatPair = Defaults.uv
        override var normal: Vec3f = Defaults.normal

        fun begin(pos: Vec3f, color: Color, uv: FloatPair, normal: Vec3f) {
            require(this.pos === Defaults.pos) {
                "Vertex\$end must be called before this Vertex can be used again!"
            }

            this.pos = pos
            this.color = color
            this.uv = uv
            this.normal = normal
        }

        override fun end() {
            VertexBuilderImpl.upload(this)

            pos = Defaults.pos
            color = Defaults.color
            uv = Defaults.uv
            normal = Defaults.normal
        }
    }

    object Defaults {
        val pos = Vec3f(0f, 0f, 0f)
        val color: Color = CommonColors.WHITE.esl
        val uv: FloatPair = FloatPair(1f, 1f)
        val normal: Vec3f = Vec3f(1f, 1f, 1f)
    }
}
