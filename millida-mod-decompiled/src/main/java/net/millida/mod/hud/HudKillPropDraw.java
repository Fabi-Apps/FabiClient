/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 */
package net.millida.mod.hud;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.hud.visual.fx.kill.KillModel;
import net.millida.core.hud.visual.fx.kill.KillModels;
import net.millida.core.hud.visual.fx.kill.KillProps;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudTextures;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_4184;
import net.minecraft.class_4587;

public final class HudKillPropDraw {
    static final int MAX_FILE = 0x100000;
    private static final Map<String, class_2960> TEXTURES = new HashMap<String, class_2960>();
    private static boolean sourced;

    private HudKillPropDraw() {
    }

    public static void submit(class_4587 pose, class_11659 collector, class_4184 camera) {
        if (!sourced) {
            KillModels.source(HudKillPropDraw::read);
            sourced = true;
        }
        KillProps props = KillProps.client();
        try {
            class_243 at = camera.method_71156();
            int batches = props.build(at.field_1352, at.field_1351, at.field_1350, FxScene.client().advance(System.currentTimeMillis()));
            for (int batch = 0; batch < batches; ++batch) {
                int quads = props.quads(batch);
                if (quads == 0) continue;
                KillModel model = props.model(batch);
                class_2960 texture = HudKillPropDraw.texture(model);
                float[] vertices = props.vertices(batch);
                collector.method_73483(pose, props.additive(batch) ? class_12249.method_76014((class_2960)texture) : class_12249.method_76000((class_2960)texture), (matrices, consumer) -> Compat.drawParticles(vertices, quads, matrices, consumer, 0xF000F0));
            }
        }
        catch (RuntimeException broken) {
            props.clear();
            ModTelemetry.error("render", broken);
        }
    }

    private static class_2960 texture(KillModel model) {
        class_2960 known = TEXTURES.get(model.name);
        if (known == null) {
            known = HudTextures.upload(model.width, model.height, model.pixels);
            TEXTURES.put(model.name, known);
        }
        return known;
    }

    static byte[] read(String path) {
        byte[] byArray;
        block10: {
            class_2960 id = class_2960.method_43902((String)"millida", (String)path);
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
                if (stream == null) break block10;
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
}

