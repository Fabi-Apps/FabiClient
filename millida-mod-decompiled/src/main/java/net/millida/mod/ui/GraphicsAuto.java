/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 *  net.minecraft.class_353
 *  net.minecraft.class_353$class_12142
 *  net.minecraft.class_353$class_354
 *  net.minecraft.class_4066
 *  net.minecraft.class_446
 *  net.minecraft.class_4667
 *  net.minecraft.class_5365
 *  net.minecraft.class_6597
 *  net.minecraft.class_7172
 *  net.minecraft.class_7172$class_7277
 */
package net.millida.mod.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.sun.management.OperatingSystemMXBean;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import net.millida.core.menu.GraphicsTier;
import net.millida.core.menu.HardwareProfile;
import net.millida.core.menu.MenuLang;
import net.millida.mod.ui.MenuV23;
import net.millida.mod.ui.SettingsIndex;
import net.millida.mod.ui.SettingsSync;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_353;
import net.minecraft.class_4066;
import net.minecraft.class_446;
import net.minecraft.class_4667;
import net.minecraft.class_5365;
import net.minecraft.class_6597;
import net.minecraft.class_7172;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class GraphicsAuto {
    private static final Map<class_446, class_7172<Boolean>> SHOWN = new WeakHashMap<class_446, class_7172<Boolean>>();
    private static class_5365 picked;

    private GraphicsAuto() {
    }

    static class_5365 pick() {
        if (picked == null) {
            picked = GraphicsAuto.choose();
        }
        return picked;
    }

    static String card() {
        String renderer = "";
        try {
            renderer = RenderSystem.getDevice().getRenderer();
        }
        catch (LinkageError | RuntimeException throwable) {
            // empty catch block
        }
        int slash = renderer.indexOf(47);
        if (slash > 0) {
            renderer = renderer.substring(0, slash);
        }
        long gigabytes = Math.round((double)Runtime.getRuntime().maxMemory() / 1.073741824E9);
        return (String)(renderer.isEmpty() ? "" : renderer.trim() + " \u00b7 ") + gigabytes + " GB";
    }

    private static class_5365 choose() {
        switch (GraphicsAuto.profile().tier) {
            case 0: {
                return class_5365.field_25427;
            }
            case 2: {
                return class_5365.field_25429;
            }
        }
        return class_5365.field_25428;
    }

    static long machineMemoryBytes() {
        return GraphicsAuto.machineMemory();
    }

    private static long machineMemory() {
        try {
            java.lang.management.OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
            if (os instanceof OperatingSystemMXBean) {
                return ((OperatingSystemMXBean)os).getTotalMemorySize();
            }
        }
        catch (LinkageError | RuntimeException throwable) {
            // empty catch block
        }
        return 0L;
    }

    private static String renderer() {
        try {
            return RenderSystem.getDevice().getRenderer();
        }
        catch (LinkageError | RuntimeException unknown) {
            return "";
        }
    }

    static HardwareProfile profile() {
        return HardwareProfile.of(GraphicsTier.of(GraphicsAuto.renderer(), Runtime.getRuntime().maxMemory()), Runtime.getRuntime().availableProcessors(), GraphicsAuto.machineMemory());
    }

    static void apply(class_310 game) {
        GraphicsAuto.apply(game, GraphicsAuto.profile());
    }

    static void apply(class_310 game, HardwareProfile profile) {
        class_5365 target;
        class_315 o = game.field_1690;
        class_5365 class_53652 = profile.tier == 0 ? class_5365.field_25427 : (target = profile.tier == 2 ? class_5365.field_25429 : class_5365.field_25428);
        if (o.method_75329().method_41753() != target) {
            o.method_75329().method_41748((class_5365)((Object)target));
        }
        o.method_42503().method_41748((Integer)((Object)profile.renderDistance));
        o.method_42510().method_41748((Integer)((Object)profile.simulationDistance));
        o.method_42475().method_41748((class_4066)((Object)(profile.particles == 0 ? class_4066.field_18197 : (profile.particles == 1 ? class_4066.field_18198 : class_4066.field_18199))));
        o.method_42433().method_41748((Boolean)((Object)profile.vsync));
        o.method_42524().method_41748((Integer)((Object)profile.maxFps));
        o.method_42517().method_41748((Double)((Object)((double)profile.entityDistance / 100.0)));
        class_6597[] modes = class_6597.values();
        o.method_41798().method_41748((class_6597)((Object)modes[Math.min(profile.chunkUpdates == 2 ? modes.length - 1 : profile.chunkUpdates, modes.length - 1)]));
        SettingsSync.profileApplied(profile);
    }

    static void attach(class_310 game, class_446 screen) {
        class_353 list = SettingsIndex.listOf((class_4667)screen);
        if (list == null) {
            return;
        }
        class_7172 preset = game.field_1690.method_75329();
        class_7172<Boolean> shown = SHOWN.get(screen);
        if (shown != null && list.method_31046(shown) != null) {
            return;
        }
        class_7172 auto = class_7172.method_41750((String)MenuLang.text("menu23.vs.auto"), (class_7172.class_7277)class_7172.method_42717((class_2561)class_2561.method_43470((String)MenuLang.text("menu23.vs.auto.tip"))), (boolean)MenuV23.prefs().graphicsAuto(), on -> {
            MenuV23.prefs().graphicsAuto((boolean)on);
            if (on.booleanValue()) {
                GraphicsAuto.apply(game);
                screen.method_75370(game.field_1690.method_75329());
            }
        });
        if (Rows.insert(game, screen, list, (class_7172<class_5365>)preset, (class_7172<Boolean>)auto)) {
            SHOWN.put(screen, (class_7172<Boolean>)auto);
        }
    }

    static void tick(class_310 game, class_446 screen) {
        class_7172<Boolean> auto = SHOWN.get(screen);
        if (auto == null || !Boolean.TRUE.equals(auto.method_41753())) {
            return;
        }
        if (game.field_1690.method_75329().method_41753() != GraphicsAuto.pick()) {
            auto.method_41748((Boolean)((Object)false));
            MenuV23.prefs().graphicsAuto(false);
            screen.method_75370(auto);
        }
    }

    private static abstract class Rows
    extends class_353 {
        private Rows() {
            super(null, 0, null);
        }

        static boolean insert(class_310 game, class_446 screen, class_353 list, class_7172<class_5365> preset, class_7172<Boolean> auto) {
            ArrayList<class_353.class_12142> entries = new ArrayList<class_353.class_12142>(list.method_25396());
            for (int i = 0; i < entries.size(); ++i) {
                class_353.class_12142 entry = (class_353.class_12142)entries.get(i);
                if (!(entry instanceof class_353.class_354) || ((class_353.class_354)entry).method_76259(preset) == null) continue;
                if (((class_353.class_354)entry).method_25396().size() == 1) {
                    entries.set(i, class_353.class_354.method_76260((class_315)game.field_1690, preset, auto, (class_4667)screen));
                } else {
                    entries.add(i + 1, class_353.class_354.method_76260((class_315)game.field_1690, auto, null, (class_4667)screen));
                }
                double scroll = list.method_44387();
                list.method_25314((Collection<class_12142>)(entries));
                list.method_44382(scroll);
                return true;
            }
            return false;
        }
    }
}

