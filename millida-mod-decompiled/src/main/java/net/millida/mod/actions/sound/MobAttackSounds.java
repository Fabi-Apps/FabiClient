/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_310
 */
package net.millida.mod.actions.sound;

import java.util.HashSet;
import java.util.Set;
import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.mob.AnimatedMobs;
import net.millida.mod.actions.sound.PackSounds;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_310;

public final class MobAttackSounds {
    private static final Set<Integer> SWINGING = new HashSet<Integer>();

    private MobAttackSounds() {
    }

    static void init() {
    }

    public static void tick(class_310 var0) {
        if (ActionsSwitch.live() && var0.field_1687 != null && !var0.method_1493()) {
            HashSet<Integer> var1 = new HashSet<Integer>();
            for (class_1297 var3 : var0.field_1687.method_18112()) {
                PackSounds.Override var7;
                AnimatedMob<?> var6;
                class_1309 var5;
                boolean var4;
                boolean bl = var4 = var3 instanceof class_1309 && Gfx.swinging(var5 = (class_1309)var3);
                if (var4) {
                    var1.add(var3.method_5628());
                }
                if (!(var3 instanceof class_1309)) continue;
                class_1309 var8 = (class_1309)var3;
                if (var3 instanceof class_1657 || !var4 || SWINGING.contains(var3.method_5628()) || (var6 = AnimatedMobs.get(var3.method_5864())) == null || !PackSounds.hasOverride(var6.id(), "attack") || (var7 = PackSounds.entityOverride(var6.id(), var3, "attack")) == null || var7.mute() || var7.id() == null) continue;
                PackSounds.playOverride(var7, var3.method_23317(), var3.method_23318(), var3.method_23321(), var3.method_5634(), "attack swing of " + var6.id() + " #" + var3.method_5628());
            }
            SWINGING.clear();
            SWINGING.addAll(var1);
        }
    }
}

