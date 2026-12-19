/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import net.millida.core.hud.visual.scene.SceneBackdrop;
import net.millida.core.hud.visual.scene.SceneShot;
import net.millida.core.menu.LogoLayout;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuBackground;
import net.millida.mod.Millida;
import net.millida.mod.ui.GameOptions;
import net.millida.mod.ui.MenuPanel;
import net.millida.mod.ui.MenuV23;
import net.millida.mod.ui.ScreenPaint;
import net.millida.mod.ui.WindowSync;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class MenuScreen
extends class_437 {
    private final MenuApp app;
    private final ScreenPaint paint = new ScreenPaint();
    private boolean faulted;

    public MenuScreen(MenuApp app) {
        super((class_2561)class_2561.method_43470((String)"FabiClient"));
        this.app = app;
    }

    public void method_25432() {
        this.app.closed();
        super.method_25432();
    }

    public void method_49589() {
        this.app.resumed();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        class_310 client = class_310.method_1551();
        if (WindowSync.check(client)) {
            return;
        }
        SceneBackdrop.motion(MenuV23.prefs().motion());
        String background = MenuBackground.effective(MenuV23.prefs());
        SceneBackdrop.choice(MenuBackground.scene(background));
        if (System.getProperty("millida.menu.flat") != null || MenuBackground.flat(background)) {
            graphics.method_25294(0, 0, this.field_22789, this.field_22790, -16777216);
        } else {
            this.method_57728(graphics, partialTick);
        }
        int ratio = MenuV23.pixelRatio() > 0 ? MenuV23.pixelRatio() : WindowSync.ratio(client);
        int guiScale = Math.max(1, client.method_22683().method_4495());
        int framebufferWidth = client.method_22683().method_4486() * guiScale;
        int screenWidth = framebufferWidth / ratio;
        int screenHeight = client.method_22683().method_4502() * guiScale / ratio;
        LogoLayout.window(client.method_22683().method_4489(), client.method_22683().method_4506(), client.method_22683().method_4489() / ratio);
        try {
            this.app.render(this.paint.bind(graphics, this.field_22793), client.method_22683().method_4486(), client.method_22683().method_4502(), screenWidth, screenHeight, mouseX, mouseY);
        }
        catch (RuntimeException broken) {
            if (!this.faulted) {
                this.faulted = true;
                Millida.platform().logger().warn("FabiClient menu page failed: " + String.valueOf(broken));
            }
            this.app.open(MenuApp.Page.MAIN);
        }
        finally {
            this.paint.flush();
        }
        int[] figure = this.app.figureRect();
        if (figure != null) {
            if (this.app.figureLive()) {
                MenuPanel.live(graphics, client, figure[0], figure[1], figure[2], figure[3], mouseX, mouseY, this.app.figureYaw(), this.app.figureMotion());
            } else {
                MenuPanel.spin(graphics, client, figure[0], figure[1], figure[2], figure[3], this.app.figureYaw());
            }
        }
    }

    private static SceneShot shot(MenuApp.Page page) {
        if (page == MenuApp.Page.NET) {
            return SceneShot.SERVERS;
        }
        if (page == MenuApp.Page.SETTINGS) {
            return SceneShot.OPTIONS;
        }
        return SceneShot.TITLE;
    }

    public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        return this.app.click((int)event.comp_4798(), (int)event.comp_4799(), event.method_74245()) || super.method_25402(event, doubleClick);
    }

    public boolean method_25403(class_11909 event, double deltaX, double deltaY) {
        return this.app.drag((int)event.comp_4798(), (int)event.comp_4799()) || super.method_25403(event, deltaX, deltaY);
    }

    public boolean method_25406(class_11909 event) {
        this.app.release((int)event.comp_4798(), (int)event.comp_4799());
        return super.method_25406(event);
    }

    public boolean method_25401(double mouseX, double mouseY, double amountX, double amountY) {
        return this.app.scrollSideways((int)mouseX, (int)mouseY, amountX) || this.app.scroll((int)mouseX, (int)mouseY, amountY) || super.method_25401(mouseX, mouseY, amountX, amountY);
    }

    public boolean method_25400(class_11905 event) {
        boolean typed = false;
        for (char character : Character.toChars(event.comp_4793())) {
            typed |= this.app.type(character);
        }
        return typed || super.method_25400(event);
    }

    public boolean method_25404(class_11908 event) {
        if (GameOptions.press(event.comp_4795()) || this.app.key(event.comp_4795(), event.method_74240() || (event.comp_4797() & 8) != 0)) {
            return true;
        }
        return super.method_25404(event);
    }

    public boolean method_25422() {
        return false;
    }

    public boolean method_25421() {
        return false;
    }
}

