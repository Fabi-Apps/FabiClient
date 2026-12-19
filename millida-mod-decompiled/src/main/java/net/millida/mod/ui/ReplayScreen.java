/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.view.ReplayView;
import net.millida.mod.rewind.replay.ReplaySession;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class ReplayScreen
extends class_437 {
    private static final int KEY_ESCAPE = 256;
    private static final ScreenPaint BAR_PAINT = new ScreenPaint();
    private static ReplayView barView;
    private static ReplaySession barSession;
    private final ScreenPaint paint = new ScreenPaint();

    public ReplayScreen() {
        super((class_2561)class_2561.method_43470((String)"FabiClient"));
    }

    private static ReplayView view() {
        ReplaySession session = ReplaySession.current();
        if (session == null) {
            barView = null;
            barSession = null;
            return null;
        }
        if (barView == null || barSession != session) {
            barView = new ReplayView(HudHooks.hud(), session);
            barSession = session;
        }
        return barView;
    }

    public static void bar(class_332 graphics) {
        class_310 minecraft = class_310.method_1551();
        ReplayView view = ReplayScreen.view();
        if (view == null || minecraft.field_1755 != null) {
            return;
        }
        ReplaySession session = ReplaySession.current();
        if (minecraft.field_1690.field_1842 && !session.exporting()) {
            return;
        }
        view.bar(BAR_PAINT.bind(graphics, minecraft.field_1772), minecraft.method_22683().method_4486(), minecraft.method_22683().method_4502(), System.currentTimeMillis());
        BAR_PAINT.flush();
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        ReplayView view = ReplayScreen.view();
        if (view == null) {
            this.method_25419();
            return;
        }
        view.render(this.paint.bind(graphics, this.field_22793), this.field_22789, this.field_22790, mouseX, mouseY, System.currentTimeMillis());
        this.paint.flush();
    }

    public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        ReplayView view = ReplayScreen.view();
        return view != null && view.click((int)event.comp_4798(), (int)event.comp_4799(), event.method_74245());
    }

    public boolean method_25403(class_11909 event, double dragX, double dragY) {
        ReplayView view = ReplayScreen.view();
        return view != null && view.drag((int)event.comp_4798(), (int)event.comp_4799());
    }

    public boolean method_25406(class_11909 event) {
        ReplayView view = ReplayScreen.view();
        return view != null && view.release((int)event.comp_4798(), (int)event.comp_4799());
    }

    public boolean method_25404(class_11908 event) {
        if (event.comp_4795() == 256) {
            ReplaySession session = ReplaySession.current();
            if (session != null && session.exporting()) {
                session.cancelExport();
            }
            this.method_25419();
            return true;
        }
        ReplayView view = ReplayScreen.view();
        if (view != null && view.key(event.comp_4795())) {
            return true;
        }
        return super.method_25404(event);
    }

    public boolean method_25421() {
        return false;
    }
}

