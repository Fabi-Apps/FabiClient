/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10055
 *  net.minecraft.class_11719
 *  net.minecraft.class_11719$class_11721
 *  net.minecraft.class_124
 *  net.minecraft.class_1309
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_2960
 *  net.minecraft.class_304
 *  net.minecraft.class_304$class_11900
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  net.minecraft.class_4608
 *  net.minecraft.class_630
 *  net.minecraft.class_638
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package net.millida.mod.compat;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import net.millida.core.model.PartMatrix;
import net.millida.core.particle.EmitterSpace;
import net.millida.mod.mixin.InventoryScreenAccessor;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_11719;
import net.minecraft.class_124;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_630;
import net.minecraft.class_638;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class Compat {
    private static class_304.class_11900 category;

    private Compat() {
    }

    public static String dimension(class_638 level) {
        return level.method_27983().method_29177().toString();
    }

    public static boolean debugOverlayShown(class_310 client) {
        return client.field_61504.method_72776();
    }

    public static class_304 keyMapping(String name, int key) {
        return new class_304(name, key, Compat.category());
    }

    private static synchronized class_304.class_11900 category() {
        if (category == null) {
            category = class_304.class_11900.method_74698((class_2960)Compat.id("millida", "cosmetics"));
        }
        return category;
    }

    public static class_2960 id(String namespace, String path) {
        return class_2960.method_60655((String)namespace, (String)path);
    }

    public static String readResource(class_2960 id) {
        String string;
        block9: {
            Optional resource = class_310.method_1551().method_1478().method_14486(id);
            if (!resource.isPresent()) {
                return null;
            }
            InputStream stream = ((class_3298)resource.get()).method_14482();
            try {
                string = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                if (stream == null) break block9;
            }
            catch (Throwable throwable) {
                try {
                    if (stream != null) {
                        try {
                            stream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception e) {
                    return null;
                }
            }
            stream.close();
        }
        return string;
    }

    public static void drawMesh(float[] vertices, int quadCount, class_4587.class_4665 matrices, class_4588 consumer, int light, int overlay) {
        Matrix4f matrix = matrices.method_23761();
        int at = 0;
        for (int quad = 0; quad < quadCount; ++quad) {
            for (int vertex = 0; vertex < 4; ++vertex) {
                consumer.method_22918((Matrix4fc)matrix, vertices[at], vertices[at + 1], vertices[at + 2]).method_1336(255, 255, 255, 255).method_22913(vertices[at + 3], vertices[at + 4]).method_22922(overlay).method_60803(light).method_60831(matrices, vertices[at + 5], vertices[at + 6], vertices[at + 7]);
                at += 8;
            }
        }
    }

    public static void clothLag(class_10055 state, float[] out) {
        out[0] = state.field_53536;
        out[1] = state.field_53537;
        out[2] = state.field_53538;
    }

    public static float[] partMatrix(class_630 part) {
        return PartMatrix.of(part.field_3657, part.field_3656, part.field_3655, part.field_3654, part.field_3675, part.field_3674);
    }

    public static void worldSpace(class_4587 pose, EmitterSpace out) {
        Matrix4f matrix = pose.method_23760().method_23761();
        float[] rows = new float[]{matrix.m00(), matrix.m10(), matrix.m20(), matrix.m30(), matrix.m01(), matrix.m11(), matrix.m21(), matrix.m31(), matrix.m02(), matrix.m12(), matrix.m22(), matrix.m32()};
        if (class_310.method_1551().field_1687 == null) {
            out.set(rows, 0.0, 0.0, 0.0, 0.0f, 0.0f, true);
            return;
        }
        class_4184 camera = class_310.method_1551().method_1561().field_4686;
        class_243 at = camera.method_71156();
        out.set(rows, at.field_1352, at.field_1351, at.field_1350, camera.method_19330(), camera.method_19329(), false);
    }

    public static void drawParticles(float[] vertices, int quadCount, class_4587.class_4665 matrices, class_4588 consumer, int light) {
        Matrix4f matrix = matrices.method_23761();
        int at = 0;
        for (int quad = 0; quad < quadCount; ++quad) {
            for (int vertex = 0; vertex < 4; ++vertex) {
                consumer.method_22918((Matrix4fc)matrix, vertices[at], vertices[at + 1], vertices[at + 2]).method_22915(vertices[at + 5], vertices[at + 6], vertices[at + 7], vertices[at + 8]).method_22913(vertices[at + 3], vertices[at + 4]).method_22922(class_4608.field_21444).method_60803(light).method_60831(matrices, 0.0f, 1.0f, 0.0f);
                at += 9;
            }
        }
    }

    public static class_2561 text(String value) {
        return class_2561.method_43470((String)value);
    }

    public static class_2561 prefixed(String prefix, class_2561 name) {
        return class_2561.method_43470((String)prefix).method_10852(name);
    }

    public static class_2561 suffixed(class_2561 name, String suffix) {
        return class_2561.method_43470((String)"").method_10852(name).method_10852((class_2561)class_2561.method_43470((String)suffix));
    }

    public static class_2561 badge(String fontGlyph, String textGlyph, char color) {
        class_2583 style = class_2583.field_24360.method_27704((class_11719)new class_11719.class_11721(Compat.id("millida", "badges")));
        return class_2561.method_43470((String)fontGlyph).method_10862(style.method_27706(class_124.field_1068));
    }

    public static class_2561 prefixedBy(class_2561 badge, class_2561 name) {
        return class_2561.method_43470((String)"").method_10852(badge).method_10852(Compat.badge("\ue004", " ", 'f')).method_10852(name);
    }

    public static class_10017 inventoryState(class_1309 entity) {
        return InventoryScreenAccessor.millida$extractRenderState(entity);
    }
}

