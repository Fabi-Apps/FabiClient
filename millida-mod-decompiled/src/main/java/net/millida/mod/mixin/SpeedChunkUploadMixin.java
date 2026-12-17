/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11517
 *  net.minecraft.class_846
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import java.util.Queue;
import net.millida.core.hud.play.PlayTweaks;
import net.minecraft.class_11517;
import net.minecraft.class_846;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_846.class})
abstract class SpeedChunkUploadMixin {
    private static final long MILLIDA$BUDGET_NANOS = 2000000L;
    @Shadow
    @Final
    private Queue<Runnable> field_4443;
    @Shadow
    @Final
    Queue<class_11517> field_61029;

    SpeedChunkUploadMixin() {
    }

    @Inject(method={"method_22761"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$smooth(CallbackInfo info) {
        class_11517 closing;
        Runnable upload;
        if (!PlayTweaks.smoothChunks()) {
            return;
        }
        long until = System.nanoTime() + 2000000L;
        do {
            if ((upload = this.field_4443.poll()) == null) continue;
            upload.run();
        } while (upload != null && System.nanoTime() < until);
        while ((closing = this.field_61029.poll()) != null) {
            closing.close();
        }
        info.cancel();
    }
}

