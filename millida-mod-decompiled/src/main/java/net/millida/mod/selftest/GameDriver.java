/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 */
package net.millida.mod.selftest;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.Wardrobe;
import net.millida.core.selftest.SelfTest;
import net.millida.core.selftest.SelfTestDriver;
import net.millida.core.selftest.VisualDriver;
import net.millida.mod.Millida;
import net.millida.mod.ui.SelfTestGame;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_442;

public final class GameDriver
implements SelfTestDriver {
    private static final String WARDROBE = "net.millida.mod.ui.WardrobeScreen";
    private static GameDriver instance;
    private VisualDriver visuals;

    public static GameDriver get() {
        if (!SelfTest.active()) {
            return null;
        }
        if (instance == null) {
            instance = new GameDriver();
        }
        return instance;
    }

    private class_310 mc() {
        return class_310.method_1551();
    }

    @Override
    public boolean titleReady() {
        class_310 mc = this.mc();
        return SelfTestGame.screen(mc) instanceof class_442 && !SelfTestGame.loading(mc) && mc.field_1687 == null;
    }

    @Override
    public boolean inWorld() {
        class_310 mc = this.mc();
        class_437 shown = SelfTestGame.screen(mc);
        if (mc.field_1687 != null && shown != null && shown.method_25421() && !this.wardrobeOpen()) {
            SelfTestGame.setScreen(mc, null);
        }
        return mc.field_1687 != null && mc.field_1724 != null && SelfTestGame.screen(mc) == null && !SelfTestGame.loading(mc);
    }

    @Override
    public UUID owner() {
        class_310 mc = this.mc();
        if (mc.field_1724 != null) {
            return mc.field_1724.method_5667();
        }
        return Millida.started() ? Millida.wardrobe().owner() : null;
    }

    @Override
    public void openWardrobe() {
        try {
            Object screen = Class.forName(WARDROBE).getConstructor(Wardrobe.class).newInstance(Millida.wardrobe());
            SelfTestGame.setScreen(this.mc(), (class_437)screen);
        }
        catch (ReflectiveOperationException e) {
            throw new IllegalStateException("\u0433\u0430\u0440\u0434\u0435\u0440\u043e\u0431\u0430 \u043d\u0435\u0442 \u0432 \u044d\u0442\u043e\u0439 \u0441\u0431\u043e\u0440\u043a\u0435: " + String.valueOf(e), e);
        }
    }

    @Override
    public boolean wardrobeOpen() {
        class_437 screen = SelfTestGame.screen(this.mc());
        return screen != null && screen.getClass().getName().equals(WARDROBE);
    }

    @Override
    public void closeScreen() {
        SelfTestGame.setScreen(this.mc(), null);
    }

    @Override
    public void screenshot(File file, SelfTestDriver.Shot done) {
        SelfTestGame.shot(this.mc(), file, done);
    }

    @Override
    public String worldUnsupported() {
        return null;
    }

    @Override
    public void openWorld(String name) {
        class_310 mc = this.mc();
        if (!new File(mc.field_1697, "saves/" + name + "/level.dat").isFile()) {
            throw new IllegalStateException("\u043d\u0435\u0442 \u0441\u043e\u0445\u0440\u0430\u043d\u0435\u043d\u0438\u044f saves/" + name);
        }
        SelfTestGame.openWorld(mc, name);
    }

    @Override
    public void camera(int mode) {
        class_310 mc = this.mc();
        SelfTestGame.camera(mc, mode);
        SelfTestGame.hideHud(mc, mode != 0);
    }

    @Override
    public void playEmote(String itemId) {
        CosmeticItem item = Millida.core().catalog().byId(itemId);
        if (item != null && Millida.wardrobe().owner() != null) {
            Millida.playEmoteNow(item);
        }
    }

    @Override
    public void stopEmote() {
        Millida.stopEmoteNow();
    }

    @Override
    public String assetState(String itemId) {
        return Millida.assets().stateOf(Millida.core().catalog().byId(itemId));
    }

    @Override
    public Map<String, Object> environment() {
        class_310 mc = this.mc();
        LinkedHashMap<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("framebufferWidth", mc.method_22683().method_4489());
        out.put("framebufferHeight", mc.method_22683().method_4506());
        out.put("windowWidth", mc.method_22683().method_4480());
        out.put("windowHeight", mc.method_22683().method_4507());
        double scale = mc.method_22683().method_4495();
        out.put("guiScale", scale);
        out.put("layer", "modern");
        return out;
    }

    @Override
    public String screenName() {
        class_437 screen = SelfTestGame.screen(this.mc());
        return screen == null ? "none" : screen.getClass().getName();
    }

    @Override
    public void quit() {
        this.mc().method_1592();
    }

    @Override
    public VisualDriver visuals() {
        if (this.visuals == null) {
            this.visuals = SelfTestGame.visuals();
        }
        return this.visuals;
    }
}

