/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10186$class_10190
 *  net.minecraft.class_1058
 *  net.minecraft.class_11659
 *  net.minecraft.class_12075
 *  net.minecraft.class_12249
 *  net.minecraft.class_1799
 *  net.minecraft.class_1920
 *  net.minecraft.class_1921
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_2561
 *  net.minecraft.class_2680
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_5819
 *  net.minecraft.class_6880
 *  net.minecraft.class_746
 *  net.minecraft.class_9331
 *  net.minecraft.class_9334
 *  net.minecraft.class_9791
 *  software.bernie.geckolib.renderer.base.GeoRenderer
 *  software.bernie.geckolib.renderer.base.RenderPassInfo$BoneUpdater
 */
package net.millida.mod.actions.compat;

import java.util.List;
import net.minecraft.class_10017;
import net.minecraft.class_10186;
import net.minecraft.class_1058;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_12249;
import net.minecraft.class_1799;
import net.minecraft.class_1920;
import net.minecraft.class_1921;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_5819;
import net.minecraft.class_6880;
import net.minecraft.class_746;
import net.minecraft.class_9331;
import net.minecraft.class_9334;
import net.minecraft.class_9791;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class Mc {
    public static final List<class_9331<? extends class_6880<?>>> CLIMATE_COMPONENTS = List.of(class_9334.field_56508, class_9334.field_56135);

    private Mc() {
    }

    public static class_1921 cutoutCull(class_2960 texture) {
        return class_12249.method_75990((class_2960)texture);
    }

    public static class_1921 cutoutZOffset(class_2960 texture) {
        return class_12249.method_75996((class_2960)texture);
    }

    public static class_1921 cutoutDissolve(class_2960 texture, class_2960 mask) {
        return class_12249.method_76012((class_2960)mask);
    }

    public static class_5819 threadRandom(long seed) {
        return class_5819.method_43049((long)seed);
    }

    public static long dayTime(class_1937 level) {
        return level.method_8532();
    }

    public static void overlay(class_746 player, class_2561 text) {
        player.method_7353(text, true);
    }

    public static class_10186.class_10190 babyArmor() {
        return null;
    }

    public static class_6880<?> chickenVariant(class_1799 stack) {
        return stack.method_58694(class_9334.field_56595) == null ? null : (class_6880)((class_9791)stack.method_58694(class_9334.field_56595)).method_60739(class_310.method_1551().field_1687 == null ? null : class_310.method_1551().field_1687.method_30349()).orElse(null);
    }

    public static class_1058 particleSprite(class_2680 state) {
        return class_310.method_1551().method_1541().method_3351().method_3339(state);
    }

    public static int terrainTint(class_2680 state, class_1937 level, class_2338 pos) {
        return class_310.method_1551().method_1505().method_1697(state, (class_1920)level, pos, 0);
    }

    public static Object carriedBlock(class_2680 carried) {
        return carried;
    }

    public static boolean carriedEmpty(Object block) {
        class_2680 state;
        return !(block instanceof class_2680) || (state = (class_2680)block).method_26215();
    }

    public static void submitCarried(Object block, class_4587 pose, class_11659 collector, int light, int overlay, int outline) {
        collector.method_73481(pose, (class_2680)block, light, overlay, outline);
    }

    public static <R extends class_10017> void renderPass(GeoRenderer renderer, R state, class_4587 pose, class_11659 collector, class_12075 camera, RenderPassInfo.BoneUpdater<R> updater) {
        ((GeoRenderer<R>)renderer).performRenderPass(state, pose, collector, camera, updater);
    }
}

