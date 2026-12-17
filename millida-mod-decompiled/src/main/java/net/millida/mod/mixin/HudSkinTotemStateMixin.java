/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10444
 *  net.minecraft.class_10444$class_10446
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package net.millida.mod.mixin;

import net.minecraft.class_10444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_10444.class})
public interface HudSkinTotemStateMixin {
    @Accessor(value="field_55340")
    public class_10444.class_10446[] millida$layers();

    @Accessor(value="field_55339")
    public int millida$activeLayerCount();
}

