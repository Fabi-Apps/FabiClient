/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.io.File;
import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.TextSetting;
import net.millida.core.hud.visual.photo.PhotoFolder;
import net.millida.core.hud.visual.photo.PhotoLook;
import net.millida.core.hud.visual.photo.PhotoSession;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="photo_mode", name="\u0424\u043e\u0442\u043e\u0440\u0435\u0436\u0438\u043c", description="\u041a\u0430\u043c\u0435\u0440\u0430 \u043e\u0431\u043b\u0435\u0442\u0430\u0435\u0442 \u0438\u0433\u0440\u043e\u043a\u0430, \u0440\u0430\u043c\u043a\u0438, \u0444\u0438\u043b\u044c\u0442\u0440\u044b \u0438 \u043f\u043e\u0434\u043f\u0438\u0441\u044c, \u0441\u043d\u0438\u043c\u043e\u043a \u0432 \u043f\u0430\u043f\u043a\u0443 FabiClient Photos", category=HudCategory.CAMERA, group=HudGroup.VISUALS, premium=true, capability="freelook", glfwKey=295)
public final class PhotoMode
extends Visual {
    static final int MASK = -1946157056;
    static final int GRID = 0x59FFFFFF;
    static final int BORDER = -1;
    static final int PAPER = -724502;
    static final int INK = -14013906;
    static final int HINT = -855638017;
    static final int HINT_BACK = -1728053248;
    static final int HINT_PAD = 4;
    static final int MAX_CAPTION = 40;
    final ChoiceSetting filter = this.choice("filter", "\u0424\u0438\u043b\u044c\u0442\u0440", "none", "none", "\u0411\u0435\u0437 \u0444\u0438\u043b\u044c\u0442\u0440\u0430", "warm", "\u0422\u0451\u043f\u043b\u044b\u0439", "cold", "\u0425\u043e\u043b\u043e\u0434\u043d\u044b\u0439", "noir", "\u041d\u0443\u0430\u0440", "sepia", "\u0421\u0435\u043f\u0438\u044f", "vintage", "\u0412\u0438\u043d\u0442\u0430\u0436", "vivid", "\u0421\u043e\u0447\u043d\u044b\u0439");
    final ChoiceSetting frame = this.choice("frame", "\u0420\u0430\u043c\u043a\u0430", "none", "none", "\u0411\u0435\u0437 \u0440\u0430\u043c\u043a\u0438", "thin", "\u0422\u043e\u043d\u043a\u0430\u044f", "polaroid", "\u041f\u043e\u043b\u0430\u0440\u043e\u0438\u0434", "film", "\u041a\u0438\u043d\u043e");
    final ChoiceSetting format = this.choice("format", "\u0424\u043e\u0440\u043c\u0430\u0442", "screen", "screen", "\u041a\u0430\u043a \u044d\u043a\u0440\u0430\u043d", "9:16", "9:16 \u0434\u043b\u044f \u0438\u0441\u0442\u043e\u0440\u0438\u0439", "1:1", "1:1", "4:5", "4:5");
    final TextSetting caption = this.text("caption", "\u041f\u043e\u0434\u043f\u0438\u0441\u044c", 40);
    final BoolSetting stamp = this.bool("stamp", "\u0414\u0430\u0442\u0430 \u0438 \u0441\u0435\u0440\u0432\u0435\u0440", true);
    final BoolSetting grid = this.bool("grid", "\u0421\u0435\u0442\u043a\u0430 \u0442\u0440\u0435\u0442\u0435\u0439", true);
    final BoolSetting front = this.bool("front", "\u041d\u0430\u0447\u0438\u043d\u0430\u0442\u044c \u0441\u043f\u0435\u0440\u0435\u0434\u0438", true);
    final IntSetting poseRepeat = this.slider("poseRepeat", "\u041f\u043e\u0432\u0442\u043e\u0440\u044f\u0442\u044c \u043f\u043e\u0437\u0443 \u043a\u0430\u0436\u0434\u044b\u0435", 0, 30, 1, 0, " \u0441");

    @Override
    public File folder() {
        return PhotoFolder.folder();
    }

    @Subscribe
    void tick(TickEvent event) {
        ModuleState state;
        Hud hud = HudHooks.hud();
        ModuleState moduleState = state = hud == null ? null : hud.state(this.id());
        if (state != null) {
            PhotoSession.tick(hud, state, event.game, event.now);
        }
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        if (context.preview || !PhotoSession.orbiting() || PhotoSession.shooting()) {
            return;
        }
        HudCanvas canvas = context.canvas;
        int tint = PhotoLook.previewTint((String)this.filter.get());
        if (tint != 0) {
            canvas.fill(0, 0, width, height, tint);
        }
        int[] box = PhotoLook.crop((String)this.format.get(), width, height);
        int left = box[0];
        int top = box[1];
        int right = box[0] + box[2];
        int bottom = box[1] + box[3];
        if (left > 0) {
            canvas.fill(0, 0, left, height, -1946157056);
            canvas.fill(right, 0, width, height, -1946157056);
        }
        if (top > 0) {
            canvas.fill(left, 0, right, top, -1946157056);
            canvas.fill(left, bottom, right, height, -1946157056);
        }
        this.frame(context, left, top, right, bottom);
        if (((Boolean)this.grid.get()).booleanValue()) {
            int w = right - left;
            int h = bottom - top;
            for (int i = 1; i <= 2; ++i) {
                int x = left + w * i / 3;
                int y = top + h * i / 3;
                canvas.fill(x, top, x + 1, bottom, 0x59FFFFFF);
                canvas.fill(left, y, right, y + 1, 0x59FFFFFF);
            }
        }
        this.hint(context, width, height);
    }

    private void frame(HudContext context, int left, int top, int right, int bottom) {
        String text;
        HudCanvas canvas = context.canvas;
        String kind = (String)this.frame.get();
        int w = right - left;
        int h = bottom - top;
        String string = text = this.caption.get() == null ? "" : ((String)this.caption.get()).trim();
        if ("thin".equals(kind)) {
            int b = Math.max(1, Math.round((float)Math.min(w, h) * 0.012f));
            canvas.fill(left, top, right, top + b, -1);
            canvas.fill(left, bottom - b, right, bottom, -1);
            canvas.fill(left, top, left + b, bottom, -1);
            canvas.fill(right - b, top, right, bottom, -1);
        } else {
            if ("polaroid".equals(kind)) {
                int side = Math.max(2, Math.round((float)w * 0.04f));
                int base = Math.max(8, Math.round((float)w * 0.16f));
                canvas.fill(left, top, right, top + side, -724502);
                canvas.fill(left, bottom - base, right, bottom, -724502);
                canvas.fill(left, top + side, left + side, bottom - base, -724502);
                canvas.fill(right - side, top + side, right, bottom - base, -724502);
                if (!text.isEmpty()) {
                    context.text(text, left + (w - context.width(text)) / 2, bottom - base / 2 - 4, -14013906);
                }
                return;
            }
            if ("film".equals(kind)) {
                int bar = Math.max(0, Math.round(((float)h - (float)w / 2.39f) / 2.0f));
                canvas.fill(left, top, right, top + bar, -16777216);
                canvas.fill(left, bottom - bar, right, bottom, -16777216);
                if (!text.isEmpty() && bar > 9) {
                    context.text(text, left + (w - context.width(text)) / 2, bottom - bar / 2 - 4, -1);
                }
                return;
            }
        }
        if (!text.isEmpty()) {
            int margin = Math.max(6, Math.round((float)Math.min(w, h) * 0.03f));
            context.text(text, left + margin, bottom - margin - 9, -1);
        }
    }

    private void hint(HudContext context, int width, int height) {
        String first = Lang.or("module.photo_mode.hint", "Enter: \u0441\u043d\u0438\u043c\u043e\u043a | \u0421\u0442\u0440\u0435\u043b\u043a\u0438 \u0432\u043b\u0435\u0432\u043e \u0438 \u0432\u043f\u0440\u0430\u0432\u043e: \u0444\u0438\u043b\u044c\u0442\u0440 | \u0412\u0432\u0435\u0440\u0445 \u0438 \u0432\u043d\u0438\u0437: \u0440\u0430\u043c\u043a\u0430 | F1: \u0431\u0435\u0437 \u0438\u043d\u0442\u0435\u0440\u0444\u0435\u0439\u0441\u0430");
        String second = Lang.or("module.photo_mode.hint_more", "Home: \u043a\u0430\u043c\u0435\u0440\u0430 | Page Up \u0438 Page Down: \u043f\u043e\u0437\u0430 | End: \u0441\u043d\u044f\u0442\u044c \u043f\u043e\u0437\u0443 | O: \u043f\u0430\u043f\u043a\u0430 \u0441\u043d\u0438\u043c\u043a\u043e\u0432");
        int y = height - 18 - 20;
        this.line(context, first, width, y);
        this.line(context, second, width, y + 9 + 8);
    }

    private void line(HudContext context, String text, int width, int y) {
        int w = context.width(text);
        int x = (width - w) / 2;
        context.canvas.fill(x - 4, y - 4, x + w + 4, y + 9 + 4, -1728053248);
        context.text(text, x, y, -855638017);
    }
}

