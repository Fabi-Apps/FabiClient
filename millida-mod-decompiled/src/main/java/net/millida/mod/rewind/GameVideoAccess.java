/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12393
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 *  net.minecraft.class_4063
 *  net.minecraft.class_4066
 *  net.minecraft.class_5365
 *  net.minecraft.class_6597
 *  net.minecraft.class_7172
 *  net.minecraft.class_9927
 */
package net.millida.mod.rewind;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.millida.core.hud.GameVideo;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.play.PlayTweaks;
import net.minecraft.class_12393;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_4063;
import net.minecraft.class_4066;
import net.minecraft.class_5365;
import net.minecraft.class_6597;
import net.minecraft.class_7172;
import net.minecraft.class_9927;

public final class GameVideoAccess
implements GameVideo.Access {
    private static boolean installed;
    private static boolean offered;
    private static boolean foliageHidden;

    private GameVideoAccess() {
    }

    public static void install() {
        if (!installed) {
            installed = true;
            GameVideo.access(new GameVideoAccess());
        }
    }

    public static void offer() {
        boolean foliage;
        if (!offered && HudHooks.hud() != null) {
            offered = true;
            HudHooks.provide("optimization.deep", "culling", "light_entities");
        }
        if ((foliage = PlayTweaks.hidesFoliage()) != foliageHidden) {
            foliageHidden = foliage;
            class_310 minecraft = class_310.method_1551();
            if (minecraft.field_1687 != null) {
                minecraft.field_1769.method_3279();
            }
        }
    }

    @Override
    public Map<String, String> read() {
        class_315 o = class_310.method_1551().field_1690;
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        out.put("graphics", ((class_5365)o.method_75329().method_41753()).name());
        out.put("renderDistance", String.valueOf(o.method_42503().method_41753()));
        out.put("simulationDistance", String.valueOf(o.method_42510().method_41753()));
        out.put("clouds", ((class_4063)o.method_42528().method_41753()).name());
        out.put("smoothLighting", String.valueOf(o.method_41792().method_41753()));
        out.put("entityShadows", String.valueOf(o.method_42435().method_41753()));
        out.put("biomeBlend", String.valueOf(o.method_41805().method_41753()));
        out.put("mipmaps", String.valueOf(o.method_42563().method_41753()));
        out.put("particles", ((class_4066)o.method_42475().method_41753()).name());
        out.put("vsync", String.valueOf(o.method_42433().method_41753()));
        out.put("maxFps", String.valueOf(o.method_42524().method_41753()));
        out.put("entityDistance", String.valueOf(o.method_42517().method_41753()));
        out.put("chunkFade", String.valueOf(o.method_76253().method_41753()));
        out.put("weatherRadius", String.valueOf(o.method_75333().method_41753()));
        out.put("cutoutLeaves", String.valueOf(o.method_75334().method_41753()));
        out.put("vignette", String.valueOf(o.method_75335().method_41753()));
        out.put("improvedTransparency", String.valueOf(o.method_75337().method_41753()));
        out.put("chunkUpdates", ((class_6597)o.method_41798().method_41753()).name());
        out.put("menuBlur", String.valueOf(o.method_57702().method_41753()));
        out.put("textureFiltering", ((class_12393)o.method_76747().method_41753()).name());
        out.put("anisotropy", String.valueOf(o.method_76247().method_41753()));
        out.put("inactivityFps", ((class_9927)o.method_61970().method_41753()).name());
        return out;
    }

    @Override
    public void apply(Map<String, String> values) {
        class_310 minecraft = class_310.method_1551();
        minecraft.execute(() -> {
            class_315 o = minecraft.field_1690;
            String graphics = (String)values.get("graphics");
            if (graphics != null) {
                try {
                    class_5365 preset = class_5365.valueOf((String)graphics);
                    if (preset != class_5365.field_63461) {
                        o.method_75317(preset);
                    }
                }
                catch (IllegalArgumentException illegalArgumentException) {
                }
            }
            GameVideoAccess.whole((String)values.get("renderDistance"), arg_0 -> ((class_7172)o.method_42503()).method_41748(arg_0));
            GameVideoAccess.whole((String)values.get("simulationDistance"), arg_0 -> ((class_7172)o.method_42510()).method_41748(arg_0));
            GameVideoAccess.named((String)values.get("clouds"), class_4063.class, o.method_42528());
            GameVideoAccess.truth((String)values.get("smoothLighting"), (class_7172<Boolean>)o.method_41792());
            GameVideoAccess.truth((String)values.get("entityShadows"), (class_7172<Boolean>)o.method_42435());
            GameVideoAccess.whole((String)values.get("biomeBlend"), arg_0 -> ((class_7172)o.method_41805()).method_41748(arg_0));
            GameVideoAccess.whole((String)values.get("mipmaps"), arg_0 -> ((class_7172)o.method_42563()).method_41748(arg_0));
            GameVideoAccess.named((String)values.get("particles"), class_4066.class, o.method_42475());
            GameVideoAccess.truth((String)values.get("vsync"), (class_7172<Boolean>)o.method_42433());
            GameVideoAccess.whole((String)values.get("maxFps"), arg_0 -> ((class_7172)o.method_42524()).method_41748(arg_0));
            GameVideoAccess.fraction((String)values.get("entityDistance"), (class_7172<Double>)o.method_42517());
            GameVideoAccess.fraction((String)values.get("chunkFade"), (class_7172<Double>)o.method_76253());
            GameVideoAccess.whole((String)values.get("weatherRadius"), arg_0 -> ((class_7172)o.method_75333()).method_41748(arg_0));
            GameVideoAccess.truth((String)values.get("cutoutLeaves"), (class_7172<Boolean>)o.method_75334());
            GameVideoAccess.truth((String)values.get("vignette"), (class_7172<Boolean>)o.method_75335());
            GameVideoAccess.truth((String)values.get("improvedTransparency"), (class_7172<Boolean>)o.method_75337());
            GameVideoAccess.named((String)values.get("chunkUpdates"), class_6597.class, o.method_41798());
            GameVideoAccess.whole((String)values.get("menuBlur"), arg_0 -> ((class_7172)o.method_57702()).method_41748(arg_0));
            GameVideoAccess.named((String)values.get("textureFiltering"), class_12393.class, o.method_76747());
            GameVideoAccess.whole((String)values.get("anisotropy"), arg_0 -> ((class_7172)o.method_76247()).method_41748(arg_0));
            GameVideoAccess.named((String)values.get("inactivityFps"), class_9927.class, o.method_61970());
            o.method_1640();
        });
    }

    private static void whole(String value, Consumer<Integer> set) {
        if (value == null) {
            return;
        }
        try {
            set.accept(Integer.parseInt(value.trim()));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    private static void fraction(String value, class_7172<Double> option) {
        if (value == null) {
            return;
        }
        try {
            option.method_41748((Double)((Object)Double.parseDouble(value.trim())));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    private static void truth(String value, class_7172<Boolean> option) {
        if (value != null) {
            option.method_41748((Boolean)((Object)Boolean.parseBoolean(value.trim())));
        }
    }

    private static <E extends Enum<E>> void named(String value, Class<E> type, class_7172<E> option) {
        if (value == null) {
            return;
        }
        try {
            option.method_41748(Enum.valueOf(type, value.trim()));
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }
}

