/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1132
 *  net.minecraft.class_11905
 *  net.minecraft.class_11907
 *  net.minecraft.class_11908
 *  net.minecraft.class_1267
 *  net.minecraft.class_2168
 *  net.minecraft.class_2588
 *  net.minecraft.class_276
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_318
 *  net.minecraft.class_364
 *  net.minecraft.class_3675
 *  net.minecraft.class_3675$class_306
 *  net.minecraft.class_4069
 *  net.minecraft.class_408
 *  net.minecraft.class_4264
 *  net.minecraft.class_433
 *  net.minecraft.class_437
 *  net.minecraft.class_525
 *  net.minecraft.class_8100
 *  net.minecraft.class_8100$class_4539
 */
package net.millida.mod.ui;

import java.io.File;
import net.millida.core.selftest.SelfTest;
import net.millida.core.selftest.SelfTestDriver;
import net.millida.core.selftest.VisualDriver;
import net.millida.mod.ui.HudScreen;
import net.millida.mod.ui.SelfTestGame;
import net.minecraft.class_1011;
import net.minecraft.class_1132;
import net.minecraft.class_11905;
import net.minecraft.class_11907;
import net.minecraft.class_11908;
import net.minecraft.class_1267;
import net.minecraft.class_2168;
import net.minecraft.class_2588;
import net.minecraft.class_276;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_318;
import net.minecraft.class_364;
import net.minecraft.class_3675;
import net.minecraft.class_4069;
import net.minecraft.class_408;
import net.minecraft.class_4264;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_525;
import net.minecraft.class_8100;

public final class VisualGame
implements VisualDriver {
    private static final int ENTER = 257;
    private boolean creating;

    private class_310 mc() {
        return class_310.method_1551();
    }

    @Override
    public void resize(int width, int height) {
        this.mc().method_22683().method_36813(width, height);
    }

    @Override
    public boolean enterWorld(String name, String seed) {
        class_310 mc = this.mc();
        if (new File(mc.field_1697, "saves/" + name + "/level.dat").isFile()) {
            SelfTestGame.openWorld(mc, name);
            return true;
        }
        class_437 shown = mc.field_1755;
        if (shown instanceof class_525) {
            class_8100 state = ((class_525)shown).method_48657();
            state.method_48710(name);
            state.method_48716(seed);
            state.method_48704(class_8100.class_4539.field_20626);
            state.method_48696(class_1267.field_5805);
            state.method_48713(true);
            state.method_48717(false);
            class_4264 create = VisualGame.createButton(shown);
            if (create == null) {
                throw new IllegalStateException("\u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435 \u0441\u043e\u0437\u0434\u0430\u043d\u0438\u044f \u043c\u0438\u0440\u0430 \u043d\u0435\u0442 \u043a\u043d\u043e\u043f\u043a\u0438 \u0441\u043e\u0437\u0434\u0430\u0442\u044c");
            }
            create.method_25306((class_11907)new class_11908(257, 0, 0));
            return true;
        }
        if (!this.creating) {
            this.creating = true;
            class_437 back = shown;
            class_525.method_31130((class_310)mc, () -> mc.method_1507(back));
        }
        return false;
    }

    private static class_4264 createButton(class_437 screen) {
        for (class_364 child : screen.method_25396()) {
            class_4264 found = VisualGame.buttonIn(child);
            if (found == null) continue;
            return found;
        }
        return null;
    }

    private static class_4264 buttonIn(class_364 element) {
        if (element instanceof class_4264) {
            class_4264 button = (class_4264)element;
            if (button.method_25369().method_10851() instanceof class_2588 && "selectWorld.create".equals(((class_2588)button.method_25369().method_10851()).method_11022())) {
                return button;
            }
            return null;
        }
        if (element instanceof class_4069) {
            for (class_364 child : ((class_4069)element).method_25396()) {
                class_4264 found = VisualGame.buttonIn(child);
                if (found == null) continue;
                return found;
            }
        }
        return null;
    }

    @Override
    public int[] blockPosition() {
        class_310 mc = this.mc();
        if (mc.field_1724 == null) {
            throw new IllegalStateException("\u043d\u0435\u0442 \u0438\u0433\u0440\u043e\u043a\u0430 \u0432 \u043c\u0438\u0440\u0435");
        }
        return new int[]{(int)Math.floor(mc.field_1724.method_23317()), (int)Math.floor(mc.field_1724.method_23318() + 0.01), (int)Math.floor(mc.field_1724.method_23321())};
    }

    @Override
    public void command(String command) {
        class_1132 server = this.mc().method_1576();
        if (server == null) {
            throw new IllegalStateException("\u043a\u043e\u043c\u0430\u043d\u0434\u0430 \u0431\u0435\u0437 \u0441\u0432\u043e\u0435\u0433\u043e \u0441\u0435\u0440\u0432\u0435\u0440\u0430: " + command);
        }
        server.execute(() -> {
            class_2168 source = server.method_3739().method_9217();
            server.method_3734().method_44252(source, command);
        });
    }

    private class_304 mapping(String key) {
        class_310 mc = this.mc();
        if ("attack".equals(key)) {
            return mc.field_1690.field_1886;
        }
        if ("use".equals(key)) {
            return mc.field_1690.field_1904;
        }
        if ("jump".equals(key)) {
            return mc.field_1690.field_1903;
        }
        if ("forward".equals(key)) {
            return mc.field_1690.field_1894;
        }
        if ("back".equals(key)) {
            return mc.field_1690.field_1881;
        }
        if ("left".equals(key)) {
            return mc.field_1690.field_1913;
        }
        if ("right".equals(key)) {
            return mc.field_1690.field_1849;
        }
        if ("sneak".equals(key)) {
            return mc.field_1690.field_1832;
        }
        if ("sprint".equals(key)) {
            return mc.field_1690.field_1867;
        }
        throw new IllegalArgumentException("\u043d\u0435\u0442 \u043a\u043b\u0430\u0432\u0438\u0448\u0438 " + key);
    }

    @Override
    public void click(String key) {
        class_304.method_1420((class_3675.class_306)class_3675.method_15981((String)this.mapping(key).method_1428()));
    }

    @Override
    public void hold(String key, boolean down) {
        this.mapping(key).method_23481(down);
    }

    @Override
    public void releaseKeys() {
        class_304.method_1437();
    }

    @Override
    public void fly(boolean flying) {
        class_310 mc = this.mc();
        if (mc.field_1724 != null) {
            mc.field_1724.method_31549().field_7479 = flying && mc.field_1724.method_31549().field_7478;
            mc.field_1724.method_7355();
        }
    }

    @Override
    public void chat(String message) {
        class_310 mc = this.mc();
        if (mc.field_1724 == null) {
            throw new IllegalStateException("\u0447\u0430\u0442 \u0431\u0435\u0437 \u0438\u0433\u0440\u043e\u043a\u0430");
        }
        mc.field_1724.field_3944.method_45729(message);
    }

    @Override
    public void openChat(String text) {
        this.mc().method_1507((class_437)new class_408(text, false));
    }

    @Override
    public void type(char character) {
        class_437 shown = this.mc().field_1755;
        if (shown != null) {
            shown.method_25400(new class_11905((int)character, 0));
        }
    }

    @Override
    public void clearChat() {
        this.mc().field_1705.method_1743().method_1808(false);
    }

    @Override
    public void openMenu() {
        this.mc().method_1507((class_437)new HudScreen(false));
    }

    @Override
    public void openModule(String moduleId) {
        HudScreen screen = new HudScreen(false);
        screen.openModule(moduleId);
        this.mc().method_1507((class_437)screen);
    }

    @Override
    public void openPause() {
        this.mc().method_1507((class_437)new class_433(true));
    }

    @Override
    public boolean menuOpen() {
        return this.mc().field_1755 instanceof HudScreen;
    }

    @Override
    public void tidy() {
        class_310 mc = this.mc();
        class_437 shown = mc.field_1755;
        if (mc.field_1687 != null && shown != null && shown.method_25421() && !(shown instanceof HudScreen)) {
            mc.method_1507(null);
        }
        mc.method_1566().method_2000();
    }

    @Override
    public void clearParticles() {
        class_310 mc = this.mc();
        if (mc.field_1687 != null) {
            mc.field_1713.method_48015();
        }
    }

    @Override
    public void hideHud(boolean hidden) {
        this.mc().field_1690.field_1842 = hidden;
    }

    @Override
    public void shot(File file, int width, int height, SelfTestDriver.Shot done) {
        class_318.method_1663((class_276)this.mc().method_1522(), image -> {
            class_1011 small = null;
            try {
                if (image.method_4307() == width && image.method_4323() == height) {
                    image.method_4325(file);
                } else {
                    small = new class_1011(width, height, false);
                    image.method_4300(0, 0, image.method_4307(), image.method_4323(), small);
                    small.method_4325(file);
                }
                done.done(true, null, width, height);
            }
            catch (Exception e) {
                SelfTest.log("\u0441\u043d\u0438\u043c\u043e\u043a \u0432\u0438\u0437\u0443\u0430\u043b\u0430 \u043d\u0435 \u0437\u0430\u043f\u0438\u0441\u0430\u043b\u0441\u044f: " + String.valueOf(e));
                done.done(false, e.toString(), 0, 0);
            }
            finally {
                if (small != null) {
                    small.close();
                }
                image.close();
            }
        });
    }
}

