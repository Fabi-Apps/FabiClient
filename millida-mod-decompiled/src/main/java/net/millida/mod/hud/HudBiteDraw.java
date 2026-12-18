/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_1799
 *  net.minecraft.class_1844
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_4587
 *  net.minecraft.class_7923
 *  net.minecraft.class_9334
 */
package net.millida.mod.hud;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.millida.core.hud.visual.hand.BittenItems;
import net.millida.core.hud.visual.hand.HandFeel;
import net.millida.core.model.TotemMesh;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudTextures;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1799;
import net.minecraft.class_1844;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_4587;
import net.minecraft.class_7923;
import net.minecraft.class_9334;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudBiteDraw {
    static final int MAX_PICTURES = 24;
    static final int MAX_FILE = 0x100000;
    static final int NO_TINT = -1;
    private static final Map<String, Picture> PICTURES = new LinkedHashMap<String, Picture>(16, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Picture> eldest) {
            if (this.size() <= 24) {
                return false;
            }
            HudTextures.forget(eldest.getValue().texture);
            return true;
        }
    };

    private HudBiteDraw() {
    }

    public static Picture choose(class_1799 stack) {
        int stage = HandFeel.biteStage();
        if (stage <= 0 || stack.method_7960()) {
            return null;
        }
        try {
            boolean drink = HandFeel.drinking();
            String itemId = class_7923.field_41178.method_10221((class_1792)((Object)stack.method_7909())).toString();
            int tint = drink ? HudBiteDraw.potionColor(stack) : -1;
            BittenItems.Look look = BittenItems.client().look(itemId, tint, drink, stage, HandFeel.biteStages(), HudBiteDraw::read);
            HandFeel.textured(look != null);
            if (look == null) {
                return null;
            }
            Picture known = PICTURES.get(look.key);
            if (known != null) {
                return known;
            }
            TotemMesh.Shape shape = TotemMesh.flat(look.argb, look.width, look.height);
            if (shape == null) {
                return null;
            }
            class_2960 texture = HudTextures.upload(look.width, look.height, look.argb);
            Picture made = new Picture(texture, shape, class_12249.method_76000((class_2960)texture));
            PICTURES.put(look.key, made);
            return made;
        }
        catch (RuntimeException broken) {
            ModTelemetry.error("render", broken);
            HandFeel.textured(false);
            return null;
        }
    }

    public static void submit(Picture drawn, class_4587 matrices, class_11659 queue, int light, int overlay) {
        if (drawn == null) {
            return;
        }
        try {
            float[] vertices = drawn.shape.vertices;
            int quads = drawn.shape.quads;
            queue.method_73483(matrices, drawn.type, (at, consumer) -> Compat.drawMesh(vertices, quads, at, consumer, light, overlay));
        }
        catch (RuntimeException broken) {
            ModTelemetry.error("render", broken);
        }
    }

    private static int potionColor(class_1799 stack) {
        class_1844 contents = (class_1844)stack.method_58694(class_9334.field_49651);
        return contents == null ? -1 : contents.method_8064();
    }

    static byte[] read(String namespace, String path) {
        byte[] byArray;
        block11: {
            if (namespace == null || path == null) {
                return null;
            }
            class_2960 id = class_2960.method_43902((String)namespace, (String)path);
            if (id == null) {
                return null;
            }
            Optional resource = class_310.method_1551().method_1478().method_14486(id);
            if (resource.isEmpty()) {
                return null;
            }
            InputStream stream = ((class_3298)resource.get()).method_14482();
            try {
                byte[] bytes = stream.readNBytes(0x100001);
                byte[] byArray2 = byArray = bytes.length > 0x100000 ? null : bytes;
                if (stream == null) break block11;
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
                catch (Exception unreadable) {
                    return null;
                }
            }
            stream.close();
        }
        return byArray;
    }

    public static final class Picture {
        final class_2960 texture;
        final TotemMesh.Shape shape;
        final class_1921 type;

        Picture(class_2960 texture, TotemMesh.Shape shape, class_1921 type) {
            this.texture = texture;
            this.shape = shape;
            this.type = type;
        }
    }
}

