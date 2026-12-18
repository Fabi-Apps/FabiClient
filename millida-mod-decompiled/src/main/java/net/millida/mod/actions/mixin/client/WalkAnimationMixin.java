/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10275
 *  net.minecraft.class_1309
 *  net.minecraft.class_7102
 *  net.minecraft.class_7689
 *  net.minecraft.class_8080
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.client;

import net.millida.mod.actions.bedrock.BedrockWalk;
import net.minecraft.class_10275;
import net.minecraft.class_1309;
import net.minecraft.class_7102;
import net.minecraft.class_7689;
import net.minecraft.class_8080;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_7102.class, class_7689.class, class_10275.class})
public abstract class WalkAnimationMixin
implements BedrockWalk {
    @Unique
    private final class_8080 actions$walk = new class_8080();

    @Override
    public class_8080 actions$bedrockWalk() {
        return this.actions$walk;
    }

    @Inject(method={"method_48565"}, at={@At(value="HEAD")})
    private void actions$updateBedrockWalk(float distance, CallbackInfo ci) {
        this.actions$walk.method_48568(Math.min(distance * 4.0f, 1.0f), 0.4f, ((class_1309)(Object)this).method_6109() ? 3.0f : 1.0f);
    }
}

