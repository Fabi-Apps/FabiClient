/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_761
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Coerce
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.waypoints.WaypointBeams;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudTextures;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_761.class})
public abstract class HudBeamMixin {
    @Unique
    private static final WaypointBeams millida$beams = new WaypointBeams();
    @Unique
    private static class_2960 millida$texture;

    @Unique
    private static class_2960 millida$texture() {
        if (millida$texture == null) {
            millida$texture = HudTextures.upload(4, 4, WaypointBeams.texturePixels());
        }
        return millida$texture;
    }

    @Inject(method={"method_72916"}, at={@At(value="HEAD")})
    private void millida$beams(class_4587 pose, @Coerce Object state, class_11659 collector, CallbackInfo info) {
        class_4184 camera = class_310.method_1551().method_1561().field_4686;
        class_243 at = camera.method_71156();
        int quads = millida$beams.collect(at.field_1352, at.field_1351, at.field_1350, camera.method_19330(), camera.method_19329());
        if (quads > 0) {
            float[] vertices = millida$beams.translucentVertices();
            collector.method_73483(pose, class_12249.method_76014((class_2960)HudBeamMixin.millida$texture()), (matrices, consumer) -> Compat.drawParticles(vertices, quads, matrices, consumer, 0xF000F0));
        }
    }
}

