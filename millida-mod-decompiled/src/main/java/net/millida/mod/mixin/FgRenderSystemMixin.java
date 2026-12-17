/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  org.lwjgl.glfw.GLFW
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.millida.mod.fg.FgHooks;
import net.millida.mod.fg.FramePacer;
import net.millida.mod.fg.FramePresenter;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={RenderSystem.class})
public abstract class FgRenderSystemMixin {
    @Redirect(method={"flipFrame"}, require=0, at=@At(value="INVOKE", target="Lorg/lwjgl/glfw/GLFW;glfwSwapBuffers(J)V", remap=false))
    private static void millida$fgSwap(long window) {
        FgHooks.swap();
        if (!FramePresenter.takeWindowSwapped()) {
            GLFW.glfwSwapBuffers((long)window);
        }
    }

    @Inject(method={"limitDisplayFPS"}, require=0, at={@At(value="HEAD")})
    private static void millida$fgLimiterEnter(int limit, CallbackInfo info) {
        FramePacer.onLimiterEnter();
    }

    @Inject(method={"limitDisplayFPS"}, require=0, at={@At(value="RETURN")})
    private static void millida$fgLimiterExit(int limit, CallbackInfo info) {
        FramePacer.onLimiterExit();
    }
}

