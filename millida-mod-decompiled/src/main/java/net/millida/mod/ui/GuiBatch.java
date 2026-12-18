/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.class_1044
 *  net.minecraft.class_10799
 *  net.minecraft.class_11231
 *  net.minecraft.class_11244
 *  net.minecraft.class_12137
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_4588
 *  net.minecraft.class_8030
 *  org.joml.Matrix3x2fc
 */
package net.millida.mod.ui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.class_1044;
import net.minecraft.class_10799;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_12137;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4588;
import net.minecraft.class_8030;
import org.joml.Matrix3x2fc;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class GuiBatch {
    private static final java.lang.reflect.Field FIELD_59826;
    private static final java.lang.reflect.Field FIELD_44659;
    private static volatile java.lang.reflect.Method METHOD_70919;
    private static volatile java.lang.reflect.Method METHOD_70863;
    private static volatile boolean guiStateBroken;
    private static volatile boolean guiLayerBroken;

    static {
        java.lang.reflect.Field stateField = null;
        try {
            stateField = class_332.class.getDeclaredField("field_59826");
            stateField.setAccessible(true);
        }
        catch (ReflectiveOperationException ignored) {
        }
        FIELD_59826 = stateField;

        java.lang.reflect.Field layerField = null;
        try {
            layerField = class_332.class.getDeclaredField("field_44659");
            layerField.setAccessible(true);
        }
        catch (ReflectiveOperationException ignored) {
        }
        FIELD_44659 = layerField;
    }

    private static Object guiState(class_332 graphics) {
        if (FIELD_59826 == null || guiStateBroken) {
            return null;
        }
        try {
            return FIELD_59826.get(graphics);
        }
        catch (IllegalAccessException ignored) {
            guiStateBroken = true;
            return null;
        }
    }

    private static java.lang.reflect.Method findGuiRenderMethod(Class<?> stateClass) {
        try {
            java.lang.reflect.Method m = stateClass.getMethod("method_70919", class_11244.class);
            m.setAccessible(true);
            return m;
        }
        catch (ReflectiveOperationException ignored) {
        }
        try {
            java.lang.reflect.Method m = stateClass.getDeclaredMethod("method_70919", class_11244.class);
            m.setAccessible(true);
            return m;
        }
        catch (ReflectiveOperationException ignored) {
        }
        for (java.lang.reflect.Method m : stateClass.getMethods()) {
            if ("method_70919".equals(m.getName()) && m.getParameterCount() == 1 && m.getParameterTypes()[0].isAssignableFrom(class_11244.class)) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }

    private static void guiRender(Object state, class_11244 task) {
        if (guiStateBroken) {
            return;
        }
        try {
            java.lang.reflect.Method m = METHOD_70919;
            if (m == null) {
                m = findGuiRenderMethod(state.getClass());
                if (m == null) {
                    guiStateBroken = true;
                    return;
                }
                METHOD_70919 = m;
            }
            m.invoke(state, task);
        }
        catch (ReflectiveOperationException ignored) {
            guiStateBroken = true;
        }
    }

    private static Object guiLayer(class_332 graphics) {
        if (FIELD_44659 == null || guiLayerBroken) {
            return null;
        }
        try {
            Object layer = FIELD_44659.get(graphics);
            if (layer == null) {
                return null;
            }
            java.lang.reflect.Method m = METHOD_70863;
            if (m == null) {
                m = layer.getClass().getMethod("method_70863");
                m.setAccessible(true);
                METHOD_70863 = m;
            }
            return m.invoke(layer);
        }
        catch (ReflectiveOperationException ignored) {
            guiLayerBroken = true;
            return null;
        }
    }

    private static final int FLOATS_PER_QUAD = 16;
    private RenderPipeline pipeline;
    private class_2960 texture;
    private class_11231 setup;
    private class_8030 scissor;
    private float[] vertices = new float[4096];
    private int[] colors = new int[256];
    private int quads;
    private int left;
    private int top;
    private int right;
    private int bottom;
    private static boolean clipBlocked;

    GuiBatch() {
    }

    void fill(class_332 graphics, int left, int top, int right, int bottom, int argb) {
        this.start(graphics, class_10799.field_56879, null);
        this.add((Matrix3x2fc)graphics.method_51448(), Math.max(left, right), Math.max(top, bottom), Math.min(left, right), Math.min(top, bottom), 0.0f, 0.0f, 0.0f, 0.0f, argb);
    }

    boolean image(class_332 graphics, Object texture, int x, int y, int width, int height) {
        return this.tinted(graphics, texture, x, y, width, height, -1);
    }

    boolean tinted(class_332 graphics, Object texture, int x, int y, int width, int height, int argb) {
        if (!(texture instanceof class_2960) || width <= 0 || height <= 0) {
            return false;
        }
        this.blit(graphics, (class_2960)texture, x, y, width, height, 0.0f, 1.0f, 0.0f, 1.0f, argb);
        return true;
    }

    boolean region(class_332 graphics, Object texture, int x, int y, int width, int height, int textureWidth, int textureHeight, int u, int v, int regionWidth, int regionHeight, int argb) {
        if (!(texture instanceof class_2960) || width <= 0 || height <= 0 || regionWidth <= 0 || regionHeight <= 0) {
            return false;
        }
        float textureU = u;
        float textureV = v;
        this.blit(graphics, (class_2960)texture, x, y, width, height, (textureU + 0.0f) / (float)textureWidth, (textureU + (float)regionWidth) / (float)textureWidth, (textureV + 0.0f) / (float)textureHeight, (textureV + (float)regionHeight) / (float)textureHeight, argb);
        return true;
    }

    void flush(class_332 graphics) {
        if (this.quads == 0) {
            return;
        }
        class_8030 bounds = new class_8030(this.left, this.top, this.right - this.left, this.bottom - this.top);
        try {
            Object guiStateObj = guiState(graphics);
            if (guiStateObj != null) {
                guiRender(guiStateObj, new Run(this.pipeline, this.setup, this.scissor, bounds, this.texture != null, Arrays.copyOf(this.vertices, this.quads * 16), Arrays.copyOf(this.colors, this.quads), this.quads));
            }
        }
        catch (IllegalAccessError | NoSuchFieldError incompatibleClassChangeError) {
            // empty catch block
        }
        this.quads = 0;
        this.texture = null;
        this.setup = null;
        this.pipeline = null;
        this.scissor = null;
    }

    private void blit(class_332 graphics, class_2960 id, int x, int y, int width, int height, float u0, float u1, float v0, float v1, int argb) {
        this.start(graphics, class_10799.field_56883, id);
        this.add((Matrix3x2fc)graphics.method_51448(), x, y, x + width, y + height, u0, u1, v0, v1, argb);
    }

    private static class_8030 clip(class_332 graphics) {
        if (!clipBlocked) {
            try {
                return (class_8030)guiLayer(graphics);
            }
            catch (IllegalAccessError | NoSuchFieldError blocked) {
                clipBlocked = true;
            }
        }
        return null;
    }

    private void start(class_332 graphics, RenderPipeline wanted, class_2960 id) {
        class_8030 clip = GuiBatch.clip(graphics);
        if (!(this.quads <= 0 || wanted == this.pipeline && Objects.equals(id, this.texture) && Objects.equals(clip, this.scissor))) {
            this.flush(graphics);
        }
        if (this.quads == 0) {
            this.pipeline = wanted;
            this.texture = id;
            this.scissor = clip;
            this.setup = id == null ? class_11231.method_70899() : GuiBatch.resolve(id);
        }
    }

    private static class_11231 resolve(class_2960 id) {
        class_1044 found = class_310.method_1551().method_1531().method_4619(id);
        return class_11231.method_70900((GpuTextureView)found.method_71659(), (class_12137)found.method_75484());
    }

    private void add(Matrix3x2fc pose, int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1, int argb) {
        float ax = pose.m00() * (float)x0 + pose.m10() * (float)y0 + pose.m20();
        float ay = pose.m01() * (float)x0 + pose.m11() * (float)y0 + pose.m21();
        float bx = pose.m00() * (float)x0 + pose.m10() * (float)y1 + pose.m20();
        float by = pose.m01() * (float)x0 + pose.m11() * (float)y1 + pose.m21();
        float cx = pose.m00() * (float)x1 + pose.m10() * (float)y1 + pose.m20();
        float cy = pose.m01() * (float)x1 + pose.m11() * (float)y1 + pose.m21();
        float dx = pose.m00() * (float)x1 + pose.m10() * (float)y0 + pose.m20();
        float dy = pose.m01() * (float)x1 + pose.m11() * (float)y0 + pose.m21();
        float minX = Math.min(Math.min(ax, bx), Math.min(cx, dx));
        float maxX = Math.max(Math.max(ax, bx), Math.max(cx, dx));
        float minY = Math.min(Math.min(ay, by), Math.min(cy, dy));
        float maxY = Math.max(Math.max(ay, by), Math.max(cy, dy));
        int quadLeft = (int)Math.floor(minX);
        int quadTop = (int)Math.floor(minY);
        int quadRight = quadLeft + (int)Math.ceil(maxX - minX);
        int quadBottom = quadTop + (int)Math.ceil(maxY - minY);
        if (this.scissor != null) {
            quadLeft = Math.max(quadLeft, this.scissor.method_49620());
            quadTop = Math.max(quadTop, this.scissor.method_49618());
            quadRight = Math.min(quadRight, this.scissor.method_49621());
            quadBottom = Math.min(quadBottom, this.scissor.method_49619());
            if (quadLeft >= quadRight || quadTop >= quadBottom) {
                return;
            }
        }
        if (this.quads == 0) {
            this.left = quadLeft;
            this.top = quadTop;
            this.right = quadRight;
            this.bottom = quadBottom;
        } else {
            this.left = Math.min(this.left, quadLeft);
            this.top = Math.min(this.top, quadTop);
            this.right = Math.max(this.right, quadRight);
            this.bottom = Math.max(this.bottom, quadBottom);
        }
        if (this.quads == this.colors.length) {
            this.colors = Arrays.copyOf(this.colors, this.quads * 2);
            this.vertices = Arrays.copyOf(this.vertices, this.quads * 2 * 16);
        }
        int at = this.quads * 16;
        this.put(at, ax, ay, u0, v0);
        this.put(at + 4, bx, by, u0, v1);
        this.put(at + 8, cx, cy, u1, v1);
        this.put(at + 12, dx, dy, u1, v0);
        this.colors[this.quads] = argb;
        ++this.quads;
    }

    private void put(int at, float x, float y, float u, float v) {
        this.vertices[at] = x;
        this.vertices[at + 1] = y;
        this.vertices[at + 2] = u;
        this.vertices[at + 3] = v;
    }

    private static final class Run
    implements class_11244 {
        private final RenderPipeline pipeline;
        private final class_11231 setup;
        private final class_8030 scissor;
        private final class_8030 bounds;
        private final boolean textured;
        private final float[] vertices;
        private final int[] colors;
        private final int quads;

        Run(RenderPipeline pipeline, class_11231 setup, class_8030 scissor, class_8030 bounds, boolean textured, float[] vertices, int[] colors, int quads) {
            this.pipeline = pipeline;
            this.setup = setup;
            this.scissor = scissor;
            this.bounds = bounds;
            this.textured = textured;
            this.vertices = vertices;
            this.colors = colors;
            this.quads = quads;
        }

        public void method_70917(class_4588 consumer) {
            for (int quad = 0; quad < this.quads; ++quad) {
                int color = this.colors[quad];
                int at = quad * 16;
                int corner = 0;
                while (corner < 4) {
                    class_4588 vertex = consumer.method_22912(this.vertices[at], this.vertices[at + 1], 0.0f);
                    if (this.textured) {
                        vertex.method_22913(this.vertices[at + 2], this.vertices[at + 3]);
                    }
                    vertex.method_39415(color);
                    ++corner;
                    at += 4;
                }
            }
        }

        public RenderPipeline comp_4055() {
            return this.pipeline;
        }

        public class_11231 comp_4056() {
            return this.setup;
        }

        public class_8030 comp_4069() {
            return this.scissor;
        }

        public class_8030 comp_4274() {
            return this.bounds;
        }
    }
}

