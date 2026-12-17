/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1480
 *  net.minecraft.class_1657
 *  net.minecraft.class_1922
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3486
 *  net.minecraft.class_3610
 *  org.slf4j.LoggerFactory
 */
package net.millida.mod.actions.particle;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.particle.BedrockParticles;
import net.millida.mod.actions.particle.Emitter;
import net.millida.mod.actions.particle.ParticleDef;
import net.millida.mod.actions.particle.ParticleDefs;
import net.minecraft.class_1297;
import net.minecraft.class_1480;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_3610;
import org.slf4j.LoggerFactory;

public final class ActionsSplash {
    public static final boolean ON = !"false".equals(System.getProperty("ans.waterSplash", "true"));
    private static Method context;
    private static Field pending;
    private static Field frameId;
    private static int PROBE_N;

    private ActionsSplash() {
    }

    public static void splash(class_1297 var0) {
        if (!(var0 instanceof class_1657) && PROBE_N++ < 100) {
            LoggerFactory.getLogger((String)"ans_probe").info("[ans_probe] SPLASH {} under={} inWater={} y={}", new Object[]{var0.method_5864().method_35050(), var0.method_5869(), var0.method_5799(), String.format("%.2f", var0.method_23318())});
        }
        if (!(var0 instanceof class_1480) && !var0.method_5869()) {
            double var1 = var0.method_18798().method_1033();
            ActionsSplash.emit(var0, (int)Math.max(6.0, Math.min(20.0, 6.0 + var1 * 14.0)), 0.0);
        }
    }

    public static void surface(class_1297 var0, int var1) {
        for (int var2 = 0; var2 < var1; ++var2) {
            ActionsSplash.emit(var0, 1, 0.45);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void emit(class_1297 var0, int var1, double var2) {
        ParticleDef var5;
        class_1937 var4;
        if (ON && BedrockParticles.ENABLED && (var4 = var0.method_73183()) != null && var4.method_8608() && (var5 = ParticleDefs.get("minecraft:water_splash_particle_manual")) != null) {
            try {
                if (context == null) {
                    context = BedrockParticles.class.getDeclaredMethod("context", new Class[0]);
                    context.setAccessible(true);
                    pending = BedrockParticles.class.getDeclaredField("PENDING");
                    pending.setAccessible(true);
                    frameId = BedrockParticles.class.getDeclaredField("frameId");
                    frameId.setAccessible(true);
                }
                class_2338 var6 = var0.method_24515();
                for (int var7 = 0; var7 < 2 && !var4.method_8316(var6).method_15767(class_3486.field_15517); ++var7) {
                    var6 = var6.method_10074();
                }
                for (int var27 = 0; var27 < 4 && !var4.method_8316(var6.method_10084()).method_15769() && var4.method_8316(var6.method_10084()).method_15767(class_3486.field_15517); ++var27) {
                    var6 = var6.method_10084();
                }
                if (var4.method_8316(var6.method_10084()).method_15767(class_3486.field_15517)) {
                    return;
                }
                class_3610 var28 = var4.method_8316(var6);
                if (var28.method_15767(class_3486.field_15517) && (double)((float)var6.method_10264() + var28.method_15763((class_1922)var4, var6)) - (var0.method_23318() + (double)var0.method_17682()) > 0.0) {
                    return;
                }
                double var8 = var28.method_15767(class_3486.field_15517) ? (double)((float)var6.method_10264() + var28.method_15763((class_1922)var4, var6)) + 0.05 : var0.method_23318() + 0.05;
                Emitter var10 = new Emitter(var5, (MolangContext)context.invoke(null, new Object[0]), null, null, null, false);
                double var11 = 0.0;
                double var13 = 0.0;
                if (var2 > 0.0) {
                    double var15 = Math.random() * Math.PI * 2.0;
                    double var17 = var2 * Math.sqrt(Math.random());
                    var11 = Math.cos(var15) * var17;
                    var13 = Math.sin(var15) * var17;
                }
                double var29 = var0.method_23317();
                double var30 = var0.method_23321();
                class_243 var19 = var0.method_18798();
                if (var0.field_6036 > var8 && var0.method_23318() <= var8 && var0.field_6036 - var0.method_23318() > 1.0E-6) {
                    double var31 = (var0.field_6036 - var8) / (var0.field_6036 - var0.method_23318());
                    var29 = var0.field_6014 + (var0.method_23317() - var0.field_6014) * var31;
                    var30 = var0.field_5969 + (var0.method_23321() - var0.field_5969) * var31;
                } else if (var0.method_23318() > var8 && var19.field_1351 < -0.001) {
                    double var20 = Math.min(1.5, (var0.method_23318() - var8) / -var19.field_1351);
                    var29 = var0.method_23317() + var19.field_1352 * var20;
                    var30 = var0.method_23321() + var19.field_1350 * var20;
                }
                var10.pos.set(var29 + var11, var8, var30 + var13);
                var10.rot.identity();
                var10.placed = true;
                var10.burst = var1;
                var10.setup(class_310.method_1551().method_61966().method_60637(false), 0.0, frameId.getLong(null));
                MolangContext var32 = var10.ctx.enter();
                try {
                    if (var5.creation != null) {
                        var5.creation.exec(var10.ctx);
                    }
                }
                finally {
                    MolangContext.restore(var32);
                }
                ((List)pending.get(null)).add(var10);
            }
            catch (ReflectiveOperationException | RuntimeException exception) {
                // empty catch block
            }
        }
    }
}

