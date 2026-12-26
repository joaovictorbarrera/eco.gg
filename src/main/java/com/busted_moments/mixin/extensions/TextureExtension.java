package com.busted_moments.mixin.extensions;

import com.wynntils.services.map.pois.TerritoryPoi;
import com.wynntils.utils.render.Texture;
import net.essentuan.esl.color.Color;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = Texture.class, remap = false)
public abstract class TextureExtension implements com.busted_moments.client.framework.render.Texture {
   @Shadow public abstract Identifier identifier();

   @Shadow public abstract int width();

   @Shadow public abstract int height();

   @NotNull
   @Override
   public Identifier getResource() {
      return this.identifier();
   }

   @Override
   public float getWidth() {
      return this.width();
   }

   @Override
   public float getHeight() {
      return this.height();
   }

   @Override
   public void render(@NotNull GuiGraphics graphics, float x, float y, float width, float height, int ux, int uy, Color color) {
      com.busted_moments.client.framework.render.Texture.DefaultImpls.render(
              this,
              graphics,
              x,
              y,
              width,
              height,
              ux,
              uy,
              color
      );
   }

}
