/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.fight.Charge;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.modules.impl.combat.HitMarkers;
import net.millida.core.hud.modules.impl.combat.HitTiming;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.sound.EffectSounds;

@ModuleInfo(id="attack_indicator", name="\u0418\u043d\u0434\u0438\u043a\u0430\u0442\u043e\u0440 \u0443\u0434\u0430\u0440\u0430", description="\u0417\u0430\u0440\u044f\u0434 \u0443\u0434\u0430\u0440\u0430 \u043f\u043e\u043b\u043e\u0441\u043a\u043e\u0439, \u043a\u043e\u043b\u044c\u0446\u043e\u043c \u0438\u043b\u0438 \u0442\u043e\u0447\u043a\u043e\u0439 \u0443 \u043f\u0440\u0438\u0446\u0435\u043b\u0430 \u0438\u043b\u0438 \u0443 \u0445\u043e\u0442\u0431\u0430\u0440\u0430", category=HudCategory.PVP, group=HudGroup.HUD)
public final class AttackIndicator
extends HudModule {
    static final long POP_MILLIS = 220L;
    static final int USE_WIDTH = 46;
    static final int USE_HEIGHT = 12;
    static final int USE_ICON = 10;
    static final int USE_BELOW = 12;
    static final int USE_PLATE = -1340861159;
    static final int USE_TRACK = 0x40FFFFFF;
    static final float READY_VOLUME = 0.25f;
    static final int TRACK = Integer.MIN_VALUE;
    static final int RING_TRACK = 0x33FFFFFF;
    static final int HOTBAR_HALF_WIDTH = 91;
    static final int RING_RADIUS = 7;
    static final int RING_STEPS = 48;
    static final int ACCURACY_RADIUS = 10;
    static final long ACCURACY_SHOWN_MILLIS = 8000L;
    static final float PREVIEW_ACCURACY = 0.75f;
    private final ModeSetting<Style> style = this.mode("style", "\u0412\u0438\u0434", Style.class, Style.BAR);
    private final ModeSetting<Place> place = this.mode("place", "\u0413\u0434\u0435", Place.class, Place.CROSSHAIR);
    private final ColorSetting color = this.color("color", "\u0426\u0432\u0435\u0442", -1183762, -1183762, -1, -10566401, -4748033, -11170);
    private final ColorSetting readyColor = this.color("readyColor", "\u0426\u0432\u0435\u0442 \u0433\u043e\u0442\u043e\u0432\u043d\u043e\u0441\u0442\u0438", -10566067, -10566067, -11170, -10566401, -1, -38050);
    private final BoolSetting hideFull = this.bool("hideFull", "\u041f\u0440\u044f\u0442\u0430\u0442\u044c \u043f\u0440\u0438 \u043f\u043e\u043b\u043d\u043e\u043c \u0437\u0430\u0440\u044f\u0434\u0435", true);
    private final BoolSetting readySound = this.bool("readySound", "\u0417\u0432\u0443\u043a \u0433\u043e\u0442\u043e\u0432\u043d\u043e\u0441\u0442\u0438", false);
    private final BoolSetting use = this.bool("use", "\u0417\u0430\u0440\u044f\u0434 \u043b\u0443\u043a\u0430 \u0438 \u0435\u0434\u0430", true);
    private final ColorSetting useColor = this.color("useColor", "\u0426\u0432\u0435\u0442 \u043b\u0443\u043a\u0430 \u0438 \u0435\u0434\u044b", -11170, -11170, -10566401, -10566067, -1, -4748033);
    private final ModeSetting<UseLook> useLook = this.mode("useLook", "\u0412\u0438\u0434 \u0437\u0430\u0440\u044f\u0434\u0430 \u043b\u0443\u043a\u0430 \u0438 \u0435\u0434\u044b", UseLook.class, UseLook.SAME);
    private final BoolSetting accuracyNumber = this.bool("accuracyNumber", "\u041f\u0440\u043e\u0446\u0435\u043d\u0442 \u043f\u043e\u0434 \u043a\u043e\u043b\u044c\u0446\u043e\u043c", true);
    private final HitTiming timing = new HitTiming();
    private boolean wasCharging;
    private long readyAt = -1L;

    public AttackIndicator() {
        this.useColor.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)AttackIndicator.this.use.get();
            }
        });
        this.useLook.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)AttackIndicator.this.use.get();
            }
        });
        this.accuracyNumber.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return AttackIndicator.this.style.get() == Style.ACCURACY;
            }
        });
    }

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        boolean popping;
        boolean ready;
        boolean itemBar;
        if (!context.preview) {
            this.timing.observe(context.game.attackStrength, context.hud.tracker().lastHitAt(), context.now);
        }
        boolean bl = itemBar = (Boolean)this.use.get(context) != false && this.useLook.get(context) == UseLook.ITEM;
        if (itemBar) {
            this.useBar(context, screenWidth, screenHeight);
        }
        if (this.style.get(context) == Style.ACCURACY) {
            this.accuracy(context, screenWidth, screenHeight);
            return;
        }
        Charge charge = Charge.read(context.game, (Boolean)this.use.get(context) != false && !itemBar);
        if (charge == null || context.game.screenOpen) {
            this.wasCharging = false;
            return;
        }
        boolean bl2 = ready = charge.tone == Charge.Tone.READY;
        if (charge.tone == Charge.Tone.ATTACK) {
            this.wasCharging = true;
        } else if (ready && this.wasCharging) {
            this.wasCharging = false;
            this.readyAt = context.now;
            if (((Boolean)this.readySound.get(context)).booleanValue()) {
                EffectSounds.hit("pop", 0.25f);
            }
        }
        boolean bl3 = popping = this.readyAt >= 0L && context.now - this.readyAt < 220L;
        if (ready && !popping && ((Boolean)this.hideFull.get(context)).booleanValue()) {
            return;
        }
        Place where = (Place)this.place.get(context);
        if (where == Place.CROSSHAIR && context.game.thirdPerson) {
            return;
        }
        int argb = charge.tone == Charge.Tone.ATTACK ? (Integer)this.color.get(context) : (ready ? (Integer)this.readyColor.get(context) : (Integer)this.useColor.get(context));
        float pop = popping ? 1.0f + 0.3f * (float)Math.sin(Math.PI * (double)(context.now - this.readyAt) / 220.0) : 1.0f;
        boolean nearCrosshair = where == Place.CROSSHAIR;
        int cx = screenWidth / 2;
        int cy = screenHeight / 2;
        Style form = (Style)this.style.get(context);
        if (form == Style.RING) {
            int x = nearCrosshair ? cx : cx + 91 + 6 + 7;
            int y = nearCrosshair ? cy : screenHeight - 11;
            AttackIndicator.ring(context, x, y, Math.round(7.0f * pop), charge.progress, argb);
        } else if (form == Style.DOT) {
            int x = nearCrosshair ? cx : cx + 91 + 9;
            int y = nearCrosshair ? cy + 11 : screenHeight - 11;
            AttackIndicator.dot(context, x, y, charge.progress * pop, argb);
        } else if (nearCrosshair) {
            AttackIndicator.bar(context, cx - 8, cy + 9, 16, 2, charge.progress, argb, false);
        } else {
            AttackIndicator.bar(context, cx + 91 + 6, screenHeight - 20, 4, 18, charge.progress, argb, true);
        }
    }

    private void accuracy(HudContext context, int screenWidth, int screenHeight) {
        float share;
        boolean fresh;
        if (context.game.screenOpen && !context.preview) {
            return;
        }
        Place where = (Place)this.place.get(context);
        if (where == Place.CROSSHAIR && context.game.thirdPerson) {
            return;
        }
        boolean bl = fresh = this.timing.hits() > 0 && context.now - this.timing.landedAt() <= 8000L;
        if (!context.preview && !fresh) {
            return;
        }
        float f = share = context.preview ? 0.75f : this.timing.accuracy();
        int argb = share >= 0.7f ? (Integer)this.readyColor.get(context) : (share >= 0.4f ? -11170 : -38050);
        boolean nearCrosshair = where == Place.CROSSHAIR;
        int x = nearCrosshair ? screenWidth / 2 : screenWidth / 2 + 91 + 8 + 10;
        int y = nearCrosshair ? screenHeight / 2 : screenHeight - 11;
        AttackIndicator.ring(context, x, y, 10, share, argb);
        if (((Boolean)this.accuracyNumber.get(context)).booleanValue()) {
            String text = Math.round(share * 100.0f) + "%";
            float size = 6.0f;
            float width = context.theme.labelWidth(context.canvas, text, size, true);
            context.theme.label(context.canvas, text, (float)x - width / 2.0f, nearCrosshair ? (float)(y + 10) + 3.0f : (float)(y - 10) - 9.0f, size, true, argb);
        }
    }

    private void useBar(HudContext context, int screenWidth, int screenHeight) {
        float progress;
        HudSnapshot game = context.game;
        if (game.screenOpen && !context.preview) {
            return;
        }
        float f = progress = context.preview ? 0.6f : Charge.use(game.useKind, game.useTicks, game.useDuration);
        if (progress < 0.0f) {
            return;
        }
        float left = (float)screenWidth / 2.0f - 23.0f;
        float top = (float)screenHeight / 2.0f + 12.0f;
        boolean round = context.theme.roundedCorners();
        Gfx.roundRect(context.canvas, left, top, 46.0f, 12.0f, round ? 6.0f : 0.0f, -1340861159);
        HudSnapshot.Item item = context.preview ? null : game.useItem;
        float barLeft = left + 4.0f;
        if (item != null) {
            Plates.item(context, Plates.stack(context, item), item.name, Math.round(left + 2.0f), Math.round(top + 1.0f), 10);
            barLeft = left + 10.0f + 5.0f;
        }
        float barRight = left + 46.0f - 5.0f;
        float barTop = top + 6.0f - 1.5f;
        float span = barRight - barLeft;
        int argb = progress >= 1.0f ? (Integer)this.readyColor.get(context) : (Integer)this.useColor.get(context);
        Gfx.roundRect(context.canvas, barLeft, barTop, span, 3.0f, round ? 1.5f : 0.0f, 0x40FFFFFF);
        if (progress > 0.0f) {
            Gfx.roundRect(context.canvas, barLeft, barTop, Math.max(3.0f, span * progress), 3.0f, round ? 1.5f : 0.0f, argb | 0xFF000000);
        }
    }

    private static void bar(HudContext context, int left, int top, int width, int height, float progress, int argb, boolean vertical) {
        context.canvas.fill(left, top, left + width, top + height, Integer.MIN_VALUE);
        if (vertical) {
            int filled = Math.round((float)height * progress);
            context.canvas.fill(left, top + height - filled, left + width, top + height, argb);
        } else {
            int filled = Math.round((float)width * progress);
            context.canvas.fill(left, top, left + filled, top + height, argb);
        }
    }

    private static void ring(HudContext context, int cx, int cy, int radius, float progress, int argb) {
        int lit = Math.round(48.0f * progress);
        for (int i = 0; i < 48; ++i) {
            double angle = Math.PI * 2 * (double)i / 48.0;
            int x = cx + (int)Math.round(Math.sin(angle) * (double)radius);
            int y = cy - (int)Math.round(Math.cos(angle) * (double)radius);
            context.canvas.fill(x, y, x + 1, y + 1, i < lit ? argb : 0x33FFFFFF);
        }
    }

    private static void dot(HudContext context, int cx, int cy, float scale, int argb) {
        int half = Math.max(1, Math.round(2.0f * (0.35f + 0.65f * Math.min(1.3f, scale))));
        float alpha = 0.3f + 0.7f * Math.min(1.0f, scale);
        context.canvas.fill(cx - half, cy - half, cx + half, cy + half, HitMarkers.faded(argb, alpha));
    }

    static enum Style implements Labeled
    {
        BAR("\u041f\u043e\u043b\u043e\u0441\u043a\u0430"),
        RING("\u041a\u043e\u043b\u044c\u0446\u043e"),
        DOT("\u0422\u043e\u0447\u043a\u0430"),
        ACCURACY("\u041a\u043e\u043b\u044c\u0446\u043e \u0442\u043e\u0447\u043d\u043e\u0441\u0442\u0438");

        private final String label;

        private Style(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }

        @Override
        public boolean plus() {
            return this == ACCURACY;
        }
    }

    static enum Place implements Labeled
    {
        CROSSHAIR("\u0423 \u043f\u0440\u0438\u0446\u0435\u043b\u0430"),
        HOTBAR("\u0423 \u0445\u043e\u0442\u0431\u0430\u0440\u0430");

        private final String label;

        private Place(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }

    static enum UseLook implements Labeled
    {
        SAME("\u041a\u0430\u043a \u0438\u043d\u0434\u0438\u043a\u0430\u0442\u043e\u0440"),
        ITEM("\u041f\u043e\u043b\u043e\u0441\u0430 \u0441 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u043c");

        private final String label;

        private UseLook(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

