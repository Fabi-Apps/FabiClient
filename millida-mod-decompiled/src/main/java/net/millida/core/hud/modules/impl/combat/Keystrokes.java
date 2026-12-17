/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import java.util.Locale;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="keystrokes", name="\u041d\u0430\u0436\u0430\u0442\u0438\u044f \u043a\u043b\u0430\u0432\u0438\u0448", description="WASD, \u043a\u043d\u043e\u043f\u043a\u0438 \u043c\u044b\u0448\u0438 \u0438 \u043f\u0440\u043e\u0431\u0435\u043b", category=HudCategory.PVP, group=HudGroup.HUD, at={Anchor.MIDDLE_LEFT}, x=2, y=0)
public final class Keystrokes
extends HudModule {
    private static final int PRESSED_TEXT = -16375794;
    private static final int GAP = 1;
    private static final int BAR = 7;
    private final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440 \u043a\u043b\u0430\u0432\u0438\u0448\u0438", 12, 28, 1, 18, "px");
    private final BoolSetting movement = this.bool("movement", "WASD", true);
    private final BoolSetting mouse = this.bool("mouse", "\u041a\u043d\u043e\u043f\u043a\u0438 \u043c\u044b\u0448\u0438", true);
    private final BoolSetting cps = this.bool("cps", "CPS \u043d\u0430 \u043a\u043d\u043e\u043f\u043a\u0430\u0445 \u043c\u044b\u0448\u0438", true);
    private final BoolSetting space = this.bool("space", "\u041f\u0440\u043e\u0431\u0435\u043b", true);
    private final BoolSetting sneak = this.bool("sneak", "\u041f\u0440\u0438\u0441\u0435\u0434", false);

    @Override
    public int[] measure(HudContext context) {
        int key = (Integer)this.size.get(context);
        int width = key * 3 + 2;
        int height = 0;
        if (((Boolean)this.movement.get(context)).booleanValue()) {
            height += key * 2 + 1;
        }
        if (((Boolean)this.mouse.get(context)).booleanValue()) {
            height += (height > 0 ? 1 : 0) + key;
        }
        if (((Boolean)this.space.get(context)).booleanValue()) {
            height += (height > 0 ? 1 : 0) + 7;
        }
        if (((Boolean)this.sneak.get(context)).booleanValue()) {
            height += (height > 0 ? 1 : 0) + 7 + 2;
        }
        return new int[]{width, Math.max(height, 7)};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        int key = (Integer)this.size.get(context);
        HudSnapshot game = context.game;
        int y = 0;
        if (((Boolean)this.movement.get(context)).booleanValue()) {
            Keystrokes.tile(context, key + 1, 0, key, key, Keystrokes.label(game, HudSnapshot.Key.FORWARD, "W"), game.key(HudSnapshot.Key.FORWARD));
            Keystrokes.tile(context, 0, key + 1, key, key, Keystrokes.label(game, HudSnapshot.Key.LEFT, "A"), game.key(HudSnapshot.Key.LEFT));
            Keystrokes.tile(context, key + 1, key + 1, key, key, Keystrokes.label(game, HudSnapshot.Key.BACK, "S"), game.key(HudSnapshot.Key.BACK));
            Keystrokes.tile(context, (key + 1) * 2, key + 1, key, key, Keystrokes.label(game, HudSnapshot.Key.RIGHT, "D"), game.key(HudSnapshot.Key.RIGHT));
            y = key * 2 + 2;
        }
        if (((Boolean)this.mouse.get(context)).booleanValue()) {
            int half = (width - 1) / 2;
            boolean counts = (Boolean)this.cps.get(context);
            String left = counts ? context.hud.leftCps(context.now) + " CPS" : Lang.tr("hud.keys.lmb");
            String right = counts ? context.hud.rightCps(context.now) + " CPS" : Lang.tr("hud.keys.rmb");
            Keystrokes.tile(context, 0, y, half, key, left, game.key(HudSnapshot.Key.ATTACK));
            Keystrokes.tile(context, half + 1, y, width - half - 1, key, right, game.key(HudSnapshot.Key.USE));
            y += key + 1;
        }
        if (((Boolean)this.space.get(context)).booleanValue()) {
            boolean down = game.key(HudSnapshot.Key.JUMP);
            context.theme.keyTile(context.canvas, 0, y, width, 7, down, context.style);
            int bar = width / 3;
            context.canvas.fill(bar, y + 3, width - bar, y + 3 + 1, down ? -16375794 : context.style.textColor);
            y += 8;
        }
        if (((Boolean)this.sneak.get(context)).booleanValue()) {
            Keystrokes.tile(context, 0, y, width, 9, "", game.key(HudSnapshot.Key.SNEAK));
            String text = Keystrokes.label(game, HudSnapshot.Key.SNEAK, "Shift");
            int textWidth = context.width(text);
            context.canvas.push();
            context.canvas.translate(((float)width - (float)textWidth * 0.75f) / 2.0f, y + 2);
            context.canvas.scale(0.75f);
            if (game.key(HudSnapshot.Key.SNEAK)) {
                context.plainText(text, 0, 0, -16375794);
            } else {
                context.text(text, 0, 0, context.style.textColor);
            }
            context.canvas.pop();
        }
    }

    private static String label(HudSnapshot game, HudSnapshot.Key key, String fallback) {
        String name = game.keyName(key);
        return name == null ? fallback : name.toUpperCase(Locale.ROOT);
    }

    private static void tile(HudContext context, int x, int y, int w, int h, String text, boolean down) {
        context.theme.keyTile(context.canvas, x, y, w, h, down, context.style);
        if (text.isEmpty()) {
            return;
        }
        String shown = text;
        while (shown.length() > 1 && context.width(shown) > w - 2) {
            shown = shown.substring(0, shown.length() - 1);
        }
        int textX = x + (w - context.width(shown) + 1) / 2;
        int textY = y + (h - 8) / 2;
        if (down) {
            context.plainText(shown, textX, textY, -16375794);
        } else {
            context.text(shown, textX, textY, context.style.textColor);
        }
    }
}

