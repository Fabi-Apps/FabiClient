/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1306
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1839
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.hand.HandFeel;
import net.millida.core.hud.visual.hand.HandMotion;
import net.millida.mod.compat.HudTurn;
import net.millida.mod.hud.HudSwords;
import net.millida.mod.hud.HudVisuals;
import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1839;
import net.minecraft.class_239;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets={"net/minecraft/class_759"})
public abstract class HudHandMixin {
    private static class_1799 millida$stack = class_1799.field_8037;
    private static float millida$swing;
    private static boolean millida$eating;

    @ModifyVariable(method={"method_3228", "submitArmWithItem"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private class_1799 millida$item(class_1799 stack) {
        millida$stack = stack;
        millida$eating = false;
        return stack;
    }

    @ModifyVariable(method={"method_3228", "submitArmWithItem"}, at=@At(value="HEAD"), argsOnly=true, ordinal=2, require=0)
    private float millida$swingProgress(float swing) {
        millida$swing = swing;
        return swing;
    }

    @ModifyVariable(method={"method_3224"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private float millida$noEquip(float equip) {
        HudVisuals.handSeen();
        return VisualEffects.noEquip() ? 0.0f : equip;
    }

    @Inject(method={"method_3224"}, at={@At(value="TAIL")}, require=0)
    private void millida$place(class_4587 pose, class_1306 arm, float equip, CallbackInfo info) {
        float drop;
        boolean right = arm == class_1306.field_6183;
        float[] place = VisualEffects.place(right);
        if (place != null) {
            pose.method_46416(place[0], place[1], place[2]);
            HudTurn.y(pose, place[5]);
            HudTurn.x(pose, place[4]);
            HudTurn.z(pose, place[6]);
            float scale = place[3];
            if (scale != 1.0f) {
                pose.method_22905(scale, scale, scale);
            }
        }
        if (millida$stack.method_7909() == class_1802.field_8255 && (drop = VisualEffects.shieldDrop()) > 0.0f) {
            pose.method_46416(0.0f, -drop, 0.0f);
        }
        class_310 client = class_310.method_1551();
        class_746 player = client.field_1724;
        if (player == null) {
            return;
        }
        if (player.method_6115()) {
            class_1306 using;
            class_1306 class_13062 = using = player.method_6058() == class_1268.field_5808 ? player.method_6068() : player.method_6068().method_5928();
            if (using == arm) {
                HudHandMixin.millida$turn(pose, VisualEffects.useSwing(millida$swing, right));
            }
        } else if (arm == player.method_6068() && HudSwords.sword(millida$stack)) {
            HudHandMixin.millida$turn(pose, VisualEffects.swordBlock(right, client.field_1690.field_1904.method_1434()));
        }
        if (millida$eating) {
            millida$eating = false;
            float[] meal = HudHandMixin.millida$meal(player, right);
            HudHandMixin.millida$turn(pose, meal);
            if (meal != null) {
                pose.method_22905(meal[7], meal[8], meal[9]);
            }
        }
        if (arm == player.method_6068() && !player.method_6115()) {
            HudHandMixin.millida$turn(pose, HandMotion.inspectPose(right, millida$swing, System.identityHashCode(millida$stack.method_7909()) | 1));
        }
        HudHandMixin.millida$turn(pose, HandMotion.wallPose(right, HudHandMixin.millida$wallDistance(client, player)));
    }

    private static float millida$wallDistance(class_310 client, class_746 player) {
        class_239 hit = client.field_1765;
        if (!HandMotion.wallWanted() || hit == null || hit.method_17783() != class_239.class_240.field_1332) {
            return Float.MAX_VALUE;
        }
        return (float)hit.method_17784().method_1022(player.method_5836(1.0f));
    }

    @Inject(method={"method_3218"}, at={@At(value="HEAD")}, require=0)
    private void millida$eats(CallbackInfo info) {
        millida$eating = true;
    }

    private static float[] millida$meal(class_746 player, boolean right) {
        class_1799 used = player.method_6030();
        boolean drink = used.method_7976() == class_1839.field_8946;
        float[] meal = HandFeel.eat(right, drink, player.method_6014(), System.identityHashCode(used.method_7909()));
        int crumbs = HandFeel.crumbs();
        if (crumbs > 0 && !used.method_7960()) {
            long started = System.nanoTime();
            player.method_6037(used, crumbs);
            HandFeel.crumbsSpent(System.nanoTime() - started);
        }
        return meal;
    }

    private static void millida$turn(class_4587 pose, float[] turn) {
        if (turn == null) {
            return;
        }
        pose.method_46416(turn[0], turn[1], turn[2]);
        HudTurn.y(pose, turn[3]);
        HudTurn.z(pose, turn[4]);
        HudTurn.x(pose, turn[5]);
        HudTurn.y(pose, turn[6]);
    }

    @Inject(method={"method_3217"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$swing(class_4587 pose, class_1306 arm, float progress, CallbackInfo info) {
        float[] swing = VisualEffects.swing(progress, arm == class_1306.field_6183);
        if (swing == null) {
            return;
        }
        HudHandMixin.millida$turn(pose, swing);
        info.cancel();
    }
}

