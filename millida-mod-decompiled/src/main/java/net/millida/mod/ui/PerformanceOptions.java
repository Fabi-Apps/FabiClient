/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_315
 *  net.minecraft.class_353
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_7172
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.menu.MenuLang;
import net.millida.mod.ui.SodiumScreen;
import net.minecraft.class_2561;
import net.minecraft.class_315;
import net.minecraft.class_353;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_7172;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class PerformanceOptions {
    private PerformanceOptions() {
    }

    static void add(class_353 list, class_437 from, class_315 options) {
        list.method_75365((class_2561)class_2561.method_43470((String)MenuLang.text("menu23.vs.perf")));
        list.method_20408(new class_7172[]{options.method_42503(), options.method_75329()});
        list.method_20408(new class_7172[]{options.method_42524(), options.method_42528()});
        list.method_20408(new class_7172[]{options.method_42435(), options.method_42475()});
        String label = MenuLang.text(SodiumScreen.present() ? "menu23.vs.perf.sodium" : "menu23.vs.perf.video");
        class_4185 more = class_4185.method_46430((class_2561)class_2561.method_43470((String)label), self -> SodiumScreen.open(from)).method_46432(150).method_46431();
        ArrayList<class_4185> row = new ArrayList<class_4185>();
        row.add(more);
        list.method_58227((List)row);
    }
}

