package net.millida.mod.fg;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.class_1044;
import net.minecraft.class_276;

public final class GlassTexture extends class_1044 {
   private GlassTexture(class_276 target) {
      this.field_56974 = target.method_30277();
      this.field_60597 = target.method_71639();
      this.field_63613 = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
   }

   public static class_1044 of(class_276 target) {
      return new GlassTexture(target);
   }

   public void close() {
   }
}
