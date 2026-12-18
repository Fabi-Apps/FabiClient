/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_339
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_5365
 */
package net.millida.mod.ui;

import net.millida.core.menu.HardwareProfile;
import net.millida.core.menu.MenuLang;
import net.millida.mod.ui.ButtonIcons;
import net.millida.mod.ui.GraphicsAuto;
import net.millida.mod.ui.MenuV23;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5365;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;

final class SetupScreen
extends class_437 {
    private static final class_5365[] PRESETS = new class_5365[]{class_5365.field_25427, class_5365.field_25428, class_5365.field_25429};
    private static final String[] NAMES = new String[]{"menu23.setup.fast", "menu23.setup.balance", "menu23.setup.quality"};
    private static final String[] ICONS = new String[]{"zap", "star", "sparkle"};
    private static final int BUTTON = 100;
    private static final int GAP = 4;
    private final class_437 parent;

    SetupScreen(class_437 parent) {
        super((class_2561)class_2561.method_43470((String)MenuLang.text("menu23.setup.title")));
        this.parent = parent;
    }

    protected void method_25426() {
        class_5365 now = (class_5365)this.field_22787.field_1690.method_75329().method_41753();
        int row = Math.min(100, (this.field_22789 - 16 - 8) / 3);
        int left = (this.field_22789 - row * 3 - 8) / 2;
        int y = this.field_22790 / 2 - 4;
        for (int i = 0; i < PRESETS.length; ++i) {
            class_5365 preset = PRESETS[i];
            class_4185 button = class_4185.method_46430((class_2561)class_2561.method_43470((String)MenuLang.text(NAMES[i])), self -> this.pick(preset)).method_46434(left + i * (row + 4), y, row, 20).method_46431();
            ButtonIcons.force((class_339)button, preset == now ? "check" : ICONS[i]);
            this.method_37063(button);
        }
        class_4185 done = class_4185.method_46430((class_2561)class_2561.method_43471((String)"gui.done"), self -> this.method_25419()).method_46434((this.field_22789 - 200) / 2, y + 48, 200, 20).method_46431();
        this.method_37063(done);
    }

    private void pick(class_5365 preset) {
        GraphicsAuto.apply(this.field_22787, HardwareProfile.of(preset == class_5365.field_25427 ? 0 : (preset == class_5365.field_25429 ? 2 : 1), Runtime.getRuntime().availableProcessors(), GraphicsAuto.machineMemoryBytes()));
        MenuV23.prefs().graphicsAuto(preset == GraphicsAuto.pick());
        this.field_22787.field_1690.method_1640();
        this.method_41843();
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
        super.method_25394(graphics, mouseX, mouseY, delta);
        int y = this.field_22790 / 2 - 4;
        graphics.method_27534(this.field_22793, this.field_22785, this.field_22789 / 2, y - 40, -1);
        graphics.method_27534(this.field_22793, (class_2561)class_2561.method_43470((String)GraphicsAuto.card()).method_27692(class_124.field_1080), this.field_22789 / 2, y - 24, -1);
        graphics.method_27534(this.field_22793, (class_2561)class_2561.method_43470((String)MenuLang.text("menu23.setup.note")).method_27692(class_124.field_1080), this.field_22789 / 2, y + 28, -1);
    }

    public void method_25419() {
        this.field_22787.method_1507(this.parent);
    }
}

