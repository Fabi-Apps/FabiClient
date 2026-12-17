/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10197
 *  net.minecraft.class_10201
 *  net.minecraft.class_10725
 *  net.minecraft.class_11785
 *  net.minecraft.class_12249
 *  net.minecraft.class_1309
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3879
 *  net.minecraft.class_4587
 *  net.minecraft.class_4588
 *  net.minecraft.class_8054
 *  org.joml.Quaternionfc
 *  software.bernie.geckolib.animation.state.AnimationPoint
 */
package net.millida.mod.actions.compat;

import net.minecraft.class_10197;
import net.minecraft.class_10201;
import net.minecraft.class_10725;
import net.minecraft.class_11785;
import net.minecraft.class_12249;
import net.minecraft.class_1309;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3879;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_8054;
import org.joml.Quaternionfc;
import software.bernie.geckolib.animation.state.AnimationPoint;

public final class Gfx {
    private static final int VANILLA_SWING_TICKS = 6;

    private Gfx() {
    }

    public static void rotate(class_4587 pose, Quaternionfc rotation) {
        pose.method_22907(rotation);
    }

    public static void uv3(class_4588 out, float u, float v) {
    }

    public static class_1921 translucentCull(class_2960 texture) {
        return class_12249.method_76000((class_2960)texture);
    }

    public static class_1921 armorGlint(class_2960 texture) {
        return class_12249.method_75989();
    }

    public static class_1921 shieldGlint() {
        return class_12249.method_75997();
    }

    public static class_1921 wolfArmorCracks(class_2960 texture) {
        return class_12249.method_75978((class_2960)texture);
    }

    public static class_10197 equipmentRenderer(class_10201 assets) {
        return new class_10197(assets, class_310.method_1551().method_72703().method_73025(class_10725.field_56379));
    }

    public static String trimPalettePath(class_8054 material) {
        return "trims/color_palettes/" + material.comp_3606().comp_3603().comp_3605();
    }

    public static <S> void submitModel(class_11785 collector, class_3879<? super S> model, S state, class_4587 pose, class_2960 texture, int light, int overlay, int outline) {
        collector.method_73489(model, state, pose, model.method_23500(texture), light, overlay, outline, null);
    }

    public static <S> void submitModel(class_11785 collector, class_3879<? super S> model, S state, class_4587 pose, class_1921 type, int light, int overlay, int outline) {
        collector.method_73489(model, state, pose, type, light, overlay, outline, null);
    }

    public static AnimationPoint nextPoint(AnimationPoint point, double time) {
        return point.createNext(time);
    }

    public static float swingProgress(class_1309 entity, float partialTick) {
        return entity.method_6055(partialTick);
    }

    public static boolean swinging(class_1309 entity) {
        return entity.field_6252;
    }

    public static int swingTicks(class_1309 entity) {
        return 6;
    }
}

