package com.busted_moments.client.framework.render

import com.busted_moments.client.framework.wynntils.esl
import net.essentuan.esl.color.Color
import com.wynntils.utils.colors.CustomColor
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.resources.Identifier

typealias Textures = com.wynntils.utils.render.Texture

interface Texture : Sizable {
    val resource: Identifier

    fun render(
        graphics: GuiGraphics,
        x: Float,
        y: Float,
        width: Float = this.width,
        height: Float = this.height,
        ux: Int = 0,
        uy: Int = 0,
        color: Color = CustomColor.NONE.esl
    ) {
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            resource,
            x.toInt(),
            y.toInt(),
            ux.toFloat(),
            uy.toFloat(),
            width.toInt(),
            height.toInt(),
            this.width.toInt(),
            this.height.toInt(),
            this.width.toInt(),
            this.height.toInt(),
            color.asInt()
        )
    }

    companion object {
        val EMERALD = Texture("production/emerald.png", 8, 8)
        val ORE = Texture("production/ore.png", 8, 8)
        val WOOD = Texture("production/wood.png", 8, 8)
        val FISH = Texture("production/fish.png", 8, 8)
        val CROP = Texture("production/crop.png", 8, 8)

        operator fun invoke(
            name: String,
            width: Int,
            height: Int,
            key: String = "ecogg",
            folder: String = "textures"
        ) = Texture(
            Identifier.fromNamespaceAndPath(
                key,
                if (folder.isNotEmpty())
                    "$folder/$name"
                else
                    name
            ),
            width,
            height
        )

        operator fun invoke(
            location: Identifier,
            width: Int,
            height: Int
        ): Texture = Impl(location, width.toFloat(), height.toFloat())

    }
}

private data class Impl(
    override val resource: Identifier,
    override val width: Float,
    override val height: Float
) : Texture

val Textures.texture: Texture
    get() = (this as Texture)