/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.fight.Heartbeat;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.post.LowHealth;
import net.millida.core.sound.EffectSounds;

@ModuleInfo(id="damage_tint", name="\u041a\u0440\u0430\u0441\u043d\u044b\u0439 \u043a\u0440\u0430\u0439 \u043f\u0440\u0438 \u0440\u0430\u043d\u0435\u043d\u0438\u0438", description="\u042d\u043a\u0440\u0430\u043d \u043a\u0440\u0430\u0441\u043d\u0435\u0435\u0442 \u043f\u043e \u043a\u0440\u0430\u044f\u043c, \u043a\u043e\u0433\u0434\u0430 \u043c\u0430\u043b\u043e \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u044f", category=HudCategory.VISUAL, group=HudGroup.VISUALS)
public final class DamageTint
extends HudModule {
    private static final int LAYERS = 12;
    private static final int TUNNEL_LAYERS = 16;
    private static final int TUNNEL_ALPHA = 215;
    private static final int HEART_COLOR = 14688314;
    private static final int HEART_SHINE = 16747162;
    private static final int HEART_PIXEL = 2;
    private static final int HEART_LIFT = 28;
    private static final int HEART_ABOVE_HOTBAR = 70;
    private static final String AT_HOTBAR = "hotbar";
    private static final float HEART_GROW = 0.35f;
    private static final float DUB_PHASE = 0.25f;
    private static final float LUB_PITCH = 0.55f;
    private static final float DUB_PITCH = 0.6f;
    private static final String[] HEART = new String[]{".XX.XX.", "XoXXXXX", "XXXXXXX", ".XXXXX.", "..XXX..", "...X..."};
    private final IntSetting below = this.slider("below", "\u041d\u0430\u0447\u0438\u043d\u0430\u044f \u0441", 10, 100, 10, 50, "% \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u044f");
    private final IntSetting intensity = this.slider("intensity", "\u0421\u0438\u043b\u0430", 10, 100, 10, 60, "%");
    private final BoolSetting pulse = this.bool("pulse", "\u041f\u0443\u043b\u044c\u0441 \u0441\u0435\u0440\u0434\u0446\u0430", false);
    private final BoolSetting tunnel = this.bool("tunnel", "\u0421\u0443\u0436\u0435\u043d\u0438\u0435 \u043e\u0431\u0437\u043e\u0440\u0430", false);
    private final BoolSetting grey = this.bool("grey", "\u0423\u0445\u043e\u0434 \u0432 \u0441\u0435\u0440\u044b\u0439", false);
    private final BoolSetting heart = this.bool("heart", "\u0421\u0435\u0440\u0434\u0446\u0435 \u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435", false);
    private final ChoiceSetting heartPlace = this.choice("heart_place", "\u0413\u0434\u0435 \u0441\u0435\u0440\u0434\u0446\u0435", "hotbar", "hotbar", "\u041d\u0430\u0434 \u0445\u043e\u0442\u0431\u0430\u0440\u043e\u043c", "crosshair", "\u0423 \u043f\u0440\u0438\u0446\u0435\u043b\u0430");
    private final BoolSetting heartbeat = this.bool("heartbeat", "\u0417\u0432\u0443\u043a \u0441\u0435\u0440\u0434\u0446\u0435\u0431\u0438\u0435\u043d\u0438\u044f", false);
    private float lastPhase = -1.0f;

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        float danger;
        float f = danger = context.game.canBeHurt ? LowHealth.danger(context.game.health, context.game.maxHealth, (Integer)this.below.get(context)) : 0.0f;
        if (danger <= 0.0f) {
            this.lastPhase = -1.0f;
            return;
        }
        float strength = danger * (float)((Integer)this.intensity.get(context)).intValue() / 100.0f;
        float beat = Heartbeat.at(context.now, danger);
        if (((Boolean)this.pulse.get(context)).booleanValue()) {
            strength *= beat;
        }
        if (((Boolean)this.tunnel.get(context)).booleanValue()) {
            DamageTint.tunnel(context, screenWidth, screenHeight, danger * (float)((Integer)this.intensity.get(context)).intValue() / 100.0f);
        }
        DamageTint.edges(context, screenWidth, screenHeight, strength);
        if (((Boolean)this.heart.get(context)).booleanValue()) {
            float heartY = AT_HOTBAR.equals(this.heartPlace.get(context)) ? (float)(screenHeight - 70) : (float)screenHeight / 2.0f - 28.0f;
            DamageTint.heart(context, screenWidth, heartY, danger, beat);
        }
        if (((Boolean)this.heartbeat.get(context)).booleanValue()) {
            this.sound(context.now, danger);
        } else {
            this.lastPhase = -1.0f;
        }
    }

    private static void edges(HudContext context, int screenWidth, int screenHeight, float strength) {
        int depth = Math.max(8, Math.min(screenWidth, screenHeight) / 6);
        int step = Math.max(1, depth / 12);
        for (int i = 0; i < 12; ++i) {
            int alpha = Math.round(strength * 110.0f * (1.0f - (float)i / 12.0f));
            if (alpha <= 0) continue;
            DamageTint.frame(context, screenWidth, screenHeight, i * step, step, alpha << 24 | 0xC00000);
        }
    }

    private static void tunnel(HudContext context, int screenWidth, int screenHeight, float amount) {
        int depth = Math.round((float)Math.min(screenWidth, screenHeight) * 0.32f * amount);
        if (depth < 2) {
            return;
        }
        int step = Math.max(1, depth / 16);
        int layers = Math.max(1, depth / step);
        for (int i = 0; i < layers; ++i) {
            float edge = 1.0f - (float)i / (float)layers;
            int alpha = Math.round(215.0f * amount * edge * edge);
            if (alpha <= 0) continue;
            DamageTint.frame(context, screenWidth, screenHeight, i * step, step, alpha << 24);
        }
    }

    private static void frame(HudContext context, int screenWidth, int screenHeight, int inset, int step, int color) {
        context.canvas.fill(inset, inset, screenWidth - inset, inset + step, color);
        context.canvas.fill(inset, screenHeight - inset - step, screenWidth - inset, screenHeight - inset, color);
        context.canvas.fill(inset, inset + step, inset + step, screenHeight - inset - step, color);
        context.canvas.fill(screenWidth - inset - step, inset + step, screenWidth - inset, screenHeight - inset - step, color);
    }

    private static void heart(HudContext context, int screenWidth, float centerY, float danger, float beat) {
        int alpha = Math.round(255.0f * Math.min(1.0f, 0.45f + danger * 0.55f));
        float scale = 1.0f + 0.35f * Math.max(0.0f, beat - 0.3f);
        int width = HEART[0].length() * 2;
        int height = HEART.length * 2;
        context.canvas.push();
        context.canvas.translate((float)screenWidth / 2.0f, centerY);
        context.canvas.scale(scale);
        context.canvas.translate((float)(-width) / 2.0f, (float)(-height) / 2.0f);
        for (int row = 0; row < HEART.length; ++row) {
            String line = HEART[row];
            for (int column = 0; column < line.length(); ++column) {
                char cell = line.charAt(column);
                if (cell == '.') continue;
                int rgb = cell == 'o' ? 16747162 : 14688314;
                int x = column * 2;
                int y = row * 2;
                context.canvas.fill(x, y, x + 2, y + 2, alpha << 24 | rgb);
            }
        }
        context.canvas.pop();
    }

    private void sound(long now, float danger) {
        long period = Heartbeat.period(danger);
        float phase = (float)(now % period) / (float)period;
        float volume = 0.35f + 0.65f * danger;
        if (this.lastPhase >= 0.0f) {
            if (phase < this.lastPhase) {
                EffectSounds.heartbeat(volume, 0.55f);
            } else if (this.lastPhase < 0.25f && phase >= 0.25f) {
                EffectSounds.heartbeat(volume * 0.7f, 0.6f);
            }
        }
        this.lastPhase = phase;
    }
}

