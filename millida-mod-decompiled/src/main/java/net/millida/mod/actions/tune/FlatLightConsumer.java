/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4588
 */
package net.millida.mod.actions.tune;

import net.millida.mod.actions.compat.Gfx;
import net.minecraft.class_4588;

public final class FlatLightConsumer
implements class_4588 {
    private final class_4588 out;

    public FlatLightConsumer(class_4588 var1) {
        this.out = var1;
    }

    public void method_23919(float var1, float var2, float var3, int var4, float var5, float var6, int var7, int var8, float var9, float var10, float var11) {
        this.out.method_23919(var1, var2, var3, var4, var5, var6, var7, var8, 0.0f, 1.0f, 0.0f);
    }

    public class_4588 method_22912(float var1, float var2, float var3) {
        this.out.method_22912(var1, var2, var3);
        return this;
    }

    public class_4588 method_1336(int var1, int var2, int var3, int var4) {
        this.out.method_1336(var1, var2, var3, var4);
        return this;
    }

    public class_4588 method_39415(int var1) {
        this.out.method_39415(var1);
        return this;
    }

    public class_4588 method_22913(float var1, float var2) {
        this.out.method_22913(var1, var2);
        return this;
    }

    public class_4588 method_60796(int var1, int var2) {
        this.out.method_60796(var1, var2);
        return this;
    }

    public class_4588 method_22921(int var1, int var2) {
        this.out.method_22921(var1, var2);
        return this;
    }

    public class_4588 setUv3(float var1, float var2) {
        Gfx.uv3(this.out, var1, var2);
        return this;
    }

    public class_4588 method_22914(float var1, float var2, float var3) {
        this.out.method_22914(0.0f, 1.0f, 0.0f);
        return this;
    }

    public class_4588 method_75298(float var1) {
        this.out.method_75298(var1);
        return this;
    }
}

