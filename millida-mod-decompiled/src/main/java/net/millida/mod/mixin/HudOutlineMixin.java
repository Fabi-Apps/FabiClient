/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_1921
 *  net.minecraft.class_2338
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_4588
 *  net.minecraft.class_761
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Coerce
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.BlockFill;
import net.millida.core.hud.visual.FeatureLook;
import net.millida.core.waypoints.WaypointBeams;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudTextures;
import net.millida.mod.hud.HudWetTargets;
import net.millida.mod.mixin.HudOutlineStateAccessor;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_761.class})
public abstract class HudOutlineMixin {
    @Unique
    private static final BlockFill millida$fill = new BlockFill();
    @Unique
    private static class_1921 millida$fillType;
    @Unique
    private static boolean millida$backing;

    @ModifyVariable(method={"method_22712", "submitHitOutline"}, at=@At(value="HEAD"), argsOnly=true, ordinal=0, require=0)
    private int millida$color(int color) {
        millida$backing = color == -16777216;
        return FeatureLook.outlineColor(color);
    }

    @ModifyVariable(method={"method_22712", "submitHitOutline"}, at=@At(value="HEAD"), argsOnly=true, ordinal=0, require=0)
    private float millida$width(float width) {
        return FeatureLook.outlineWidth(width);
    }

    @Inject(method={"method_22712"}, at={@At(value="TAIL")}, require=0)
    private void millida$drawFill(class_4587 pose, class_4588 consumer, double x, double y, double z, @Coerce Object state, int color, float width, CallbackInfo info) {
        class_2338 pos = ((HudOutlineStateAccessor)state).millida$pos();
        if (millida$backing || !HudOutlineMixin.millida$collect(state, (double)pos.method_10263() - x, (double)pos.method_10264() - y, (double)pos.method_10260() - z)) {
            return;
        }
        class_4588 buffer = HudWetTargets.buffer(class_310.method_1551(), HudOutlineMixin.millida$fillType());
        if (buffer == null) {
            return;
        }
        Compat.drawParticles(millida$fill.vertices(), millida$fill.quads(), pose.method_23760(), buffer, 0xF000F0);
    }

    @Inject(method={"submitHitOutline"}, at={@At(value="TAIL")}, require=0)
    private void millida$submitFill(class_4587 pose, class_11659 collector, class_1921 type, @Coerce Object state, int color, float width, boolean translucent, CallbackInfo info) {
        if (millida$backing || !HudOutlineMixin.millida$collect(state, 0.0, 0.0, 0.0)) {
            return;
        }
        collector.method_73483(pose, HudOutlineMixin.millida$fillType(), (matrices, consumer) -> Compat.drawParticles(millida$fill.vertices(), millida$fill.quads(), matrices, consumer, 0xF000F0));
    }

    @Unique
    private static boolean millida$collect(Object state, double x, double y, double z) {
        if (!millida$fill.begin(x, y, z)) {
            return false;
        }
        ((HudOutlineStateAccessor)state).millida$shape().method_1089((minX, minY, minZ, maxX, maxY, maxZ) -> millida$fill.box(minX, minY, minZ, maxX, maxY, maxZ));
        return millida$fill.quads() > 0;
    }

    @Unique
    private static class_1921 millida$fillType() {
        if (millida$fillType == null) {
            millida$fillType = class_12249.method_76000((class_2960)HudTextures.upload(4, 4, WaypointBeams.texturePixels()));
        }
        return millida$fillType;
    }
}

