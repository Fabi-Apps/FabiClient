/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_4587
 *  net.minecraft.class_811
 */
package net.millida.mod.hud;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.hand.HandMotion;
import net.millida.core.hud.visual.hand.WeaponMesh;
import net.millida.core.hud.visual.hand.WeaponSkins;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.mod.Millida;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudSwords;
import net.millida.mod.hud.HudTextures;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_4587;
import net.minecraft.class_811;

public final class HudWeaponDraw {
    static final int FULL_LIGHT = 0xF000F0;
    static final int MAX_FILE = 0x100000;
    private static final Map<String, Picture> PICTURES = new HashMap<String, Picture>();

    private HudWeaponDraw() {
    }

    public static Picture choose(class_1799 stack, class_811 context, Object owner) {
        if (!(HudHooks.started() && !stack.method_7960() && owner instanceof class_1657 && HudWeaponDraw.inHand(context) && HudSwords.sword(stack))) {
            return null;
        }
        try {
            class_1657 player = (class_1657)owner;
            String model = WeaponSkins.model(player == class_310.method_1551().field_1724, player.method_5477().getString(), HudWeaponDraw.equipped(player));
            return model == null ? null : HudWeaponDraw.picture(model, context.method_29998());
        }
        catch (RuntimeException broken) {
            ModTelemetry.error("render", broken);
            return null;
        }
    }

    static boolean inHand(class_811 context) {
        return context.method_29998() || context == class_811.field_4320 || context == class_811.field_4323;
    }

    static String equipped(class_1657 player) {
        if (!Millida.started()) {
            return null;
        }
        CosmeticSet set = Millida.core().cosmetics().peek(player.method_5667());
        return set == null ? null : WeaponSkins.equipped(set.activeAt(System.currentTimeMillis()));
    }

    static synchronized Picture picture(String model, boolean own) {
        Object key = own ? model + "@" : model;
        Picture known = PICTURES.get(key);
        if (known != null) {
            return known;
        }
        WeaponMesh mesh = WeaponMesh.get(model, HudWeaponDraw::read);
        if (mesh == null) {
            return null;
        }
        class_2960 texture = HudTextures.upload(mesh.width, mesh.height, mesh.pixels);
        Picture made = new Picture(mesh, mesh.quads, class_12249.method_76000((class_2960)texture), WeaponSkins.glowing(model), own);
        PICTURES.put((String)key, made);
        return made;
    }

    public static void submit(Picture drawn, class_4587 matrices, class_11659 queue, int light, int overlay) {
        if (drawn == null) {
            return;
        }
        try {
            float[] vertices = drawn.mesh.shown(drawn.own ? HandMotion.inspectProgress() : 0.0f);
            int quads = drawn.quads;
            int lit = drawn.glowing ? 0xF000F0 : light;
            queue.method_73483(matrices, drawn.type, (at, consumer) -> Compat.drawMesh(vertices, quads, at, consumer, lit, overlay));
        }
        catch (RuntimeException broken) {
            ModTelemetry.error("render", broken);
        }
    }

    static String read(String model) {
        String string;
        block10: {
            class_2960 id = class_2960.method_43902((String)"millida", (String)("cosmetics/" + model + ".bbmodel"));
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
                String string2 = string = bytes.length > 0x100000 ? null : new String(bytes, StandardCharsets.UTF_8);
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
        return string;
    }

    public static final class Picture {
        final WeaponMesh mesh;
        final int quads;
        final class_1921 type;
        final boolean glowing;
        final boolean own;

        Picture(WeaponMesh mesh, int quads, class_1921 type, boolean glowing, boolean own) {
            this.mesh = mesh;
            this.quads = quads;
            this.type = type;
            this.glowing = glowing;
            this.own = own;
        }
    }
}

