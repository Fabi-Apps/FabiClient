/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import java.lang.reflect.Method;
import net.minecraft.class_1041;
import net.millida.mod.FabiClientWindowIcon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_1041.class})
public abstract class SelfTestWindowMixin {
    @Inject(method={"<init>"}, require=0, at={@At(value="INVOKE", target="Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J")})
    private void millida$hiddenWindow(CallbackInfo info) {
        SelfTestWindowMixin.millida$hide();
    }

    @Inject(method={"<init>"}, require=0, at={@At(value="RETURN")})
    private void millida$brandWindowInit(CallbackInfo info) {
        long handle = ((class_1041)(Object)this).method_4490();
        if (handle != 0L) {
            FabiClientWindowIcon.apply(handle);
            FabiClientWindowIcon.applyTitle(handle);
        }
    }

    @Inject(method={"createGlfwWindow"}, require=0, at={@At(value="INVOKE", target="Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J")})
    private static void millida$hiddenWindowStatic(CallbackInfoReturnable<Long> info) {
        SelfTestWindowMixin.millida$hide();
    }

    @Inject(method={"createGlfwWindow"}, require=0, at={@At(value="RETURN")})
    private static void millida$brandWindowStatic(CallbackInfoReturnable<Long> info) {
        Long value = info.getReturnValue();
        long handle = value == null ? 0L : value.longValue();
        if (handle != 0L) {
            FabiClientWindowIcon.apply(handle);
            FabiClientWindowIcon.applyTitle(handle);
        }
    }

    @ModifyArg(method={"createWindow"}, require=0, index=3, at=@At(value="INVOKE", target="Lcom/mojang/renderpearl/api/device/GpuBackend;createWindow(Ljava/lang/String;IIJ)J"))
    private long millida$hiddenSdlWindow(long flags) {
        return SelfTestWindowMixin.millida$selfTest() ? flags | 8L : flags;
    }

    @Unique
    private static void millida$hide() {
        if (!SelfTestWindowMixin.millida$selfTest()) {
            return;
        }
        try {
            Class<?> glfw = Class.forName("org.lwjgl.glfw.GLFW");
            Method hint = glfw.getMethod("glfwWindowHint", Integer.TYPE, Integer.TYPE);
            int no = glfw.getField("GLFW_FALSE").getInt(null);
            hint.invoke(null, glfw.getField("GLFW_VISIBLE").getInt(null), no);
            hint.invoke(null, glfw.getField("GLFW_FOCUSED").getInt(null), no);
        }
        catch (ReflectiveOperationException error) {
            throw new IllegalStateException("FabiClient self-test cannot hide the game window", error);
        }
    }

    @Unique
    private static boolean millida$selfTest() {
        String flag = System.getProperty("millida.selftest");
        if (flag == null || flag.trim().isEmpty()) {
            flag = System.getenv("MILLIDA_SELFTEST");
        }
        return flag != null && !flag.trim().isEmpty();
    }
}

