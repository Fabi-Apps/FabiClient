/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1796
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package net.millida.mod.actions.mixin.client;

import java.util.Map;
import net.minecraft.class_1796;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_1796.class})
public interface ItemCooldownsAccessor {
    @Accessor(value="field_8024")
    public Map<?, ?> actions$cooldowns();

    @Accessor(value="field_8025")
    public int actions$tickCount();
}

