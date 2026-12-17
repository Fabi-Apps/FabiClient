/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import java.util.Locale;
import java.util.concurrent.Callable;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.fight.Charge;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.modules.impl.combat.RollingNumber;
import net.millida.core.hud.modules.impl.combat.TargetSparks;
import net.millida.core.hud.modules.impl.combat.Wear;
import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.visual.Palette;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="target_hud", name="\u0426\u0435\u043b\u044c", description="\u0413\u043e\u043b\u043e\u0432\u0430, \u0438\u043c\u044f \u0438 \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u0435 \u0442\u043e\u0433\u043e, \u043a\u043e\u0433\u043e \u0432\u044b \u0443\u0434\u0430\u0440\u0438\u043b\u0438", category=HudCategory.PVP, group=HudGroup.HUD, capability="target_hud", at={Anchor.CENTER}, x=40, y=30)
public final class Target
extends HudModule {
    private static final int WIDTH = 132;
    private static final int HEIGHT = 40;
    private static final int FACE = 30;
    private static final int GEAR = 12;
    private static final int GEAR_GAP = 2;
    private static final int CARD_WIDTH = 150;
    private static final int CARD_HEIGHT = 46;
    private static final int CARD_FACE = 34;
    private static final int COMPACT_WIDTH = 120;
    private static final int COMPACT_HEIGHT = 22;
    private static final int COMPACT_FACE = 16;
    private static final int RING_FACE = 22;
    private static final int RING_SIZE = 24;
    private static final int RING_ITEM = 9;
    private static final int RING_MIN_TEXT = 64;
    private static final int RING_STEPS = 72;
    private static final float RING_THICKNESS = 2.4f;
    static final float BAR_MILLIS = 90.0f;
    static final float TRAIL_MILLIS = 140.0f;
    static final long TRAIL_HOLD_MILLIS = 450L;
    static final long STALE_MILLIS = 1000L;
    static final long FLASH_MILLIS = 260L;
    static final int BAR_SLICES = 24;
    private static final float TRAIL_ALPHA = 0.45f;
    private static final float CHIP_TEXT = 6.5f;
    private static final float EVEN_MARGIN = 0.5f;
    private static final int ACTION_SIZE = 24;
    private static final int ACTION_GAP = 4;
    private static final int ACTION_ITEM = 12;
    private static final int ACTION_STEPS = 48;
    private static final float ACTION_THICKNESS = 2.0f;
    private final ModeSetting<Who> who = this.mode("who", "\u041a\u043e\u0433\u043e \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c", Who.class, Who.ALL);
    private final IntSetting seconds = this.slider("seconds", "\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u0434\u0435\u0440\u0436\u0430\u0442\u044c", 2, 10, 1, 4, " \u0441");
    private final BoolSetting head = this.bool("head", "\u0413\u043e\u043b\u043e\u0432\u0430", true);
    private final BoolSetting colored = this.bool("colored", "\u0426\u0432\u0435\u0442 \u043f\u043e \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u044e", false);
    private final BoolSetting weapon = this.bool("weapon", "\u041f\u0440\u0435\u0434\u043c\u0435\u0442 \u0432 \u0440\u0443\u043a\u0435", false);
    private final BoolSetting armor = this.bool("armor", "\u0411\u0440\u043e\u043d\u044f", false);
    private final ModeSetting<Look> look = this.mode("look", "\u0422\u0435\u043c\u0430", Look.class, Look.CLASSIC);
    private final BoolSetting roundHead = this.bool("roundHead", "\u0421\u043a\u0440\u0443\u0433\u043b\u0438\u0442\u044c \u0433\u043e\u043b\u043e\u0432\u0443", false);
    private final ChoiceSetting colorMode = this.choice("colorMode", "\u041e\u043a\u0440\u0430\u0441\u043a\u0430 \u043f\u043e\u043b\u043e\u0441\u044b", "solid", Palette.modes());
    private final ColorSetting color = this.color("color", "\u0426\u0432\u0435\u0442", -10566067, -10566067, -10566401, -4748033, -11170, -38050);
    private final ColorSetting color2 = this.color("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -10566401, -10566401, -4748033, -10566067, -11170, -38050);
    private final BoolSetting chip = this.bool("chip", "\u041f\u0440\u043e\u0441\u0430\u0434\u043a\u0430 \u0443\u0440\u043e\u043d\u0430", true);
    private final BoolSetting sparks = this.bool("sparks", "\u0427\u0430\u0441\u0442\u0438\u0446\u044b \u043f\u0440\u0438 \u0443\u0434\u0430\u0440\u0435", false);
    private final BoolSetting odds = this.bool("odds", "\u041a\u0442\u043e \u043f\u043e\u0431\u0435\u0436\u0434\u0430\u0435\u0442", false);
    private final BoolSetting action = this.bool("action", "\u0427\u0442\u043e \u0434\u0435\u043b\u0430\u0435\u0442 \u0441\u043e\u043f\u0435\u0440\u043d\u0438\u043a", false);
    private final HealthMotion motion = new HealthMotion();
    private final TargetSparks burst = new TargetSparks();
    private final RollingNumber rolling = new RollingNumber();
    private int brokenHeadId = Integer.MIN_VALUE;
    private String brokenHeadName;

    public Target() {
        this.weapon.visibleWhen(HudHooks.whenProvided("target_hud.gear"));
        this.armor.visibleWhen(HudHooks.whenProvided("target_hud.gear"));
        this.colored.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return Target.this.look.get() == Look.CLASSIC;
            }
        });
        this.colorMode.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return Target.this.look.get() != Look.CLASSIC || (Boolean)Target.this.colored.get() == false;
            }
        });
        this.color.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return !"chroma".equals(Target.this.colorMode.get()) && (Target.this.look.get() != Look.CLASSIC || (Boolean)Target.this.colored.get() == false);
            }
        });
        this.color2.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return "gradient".equals(Target.this.colorMode.get()) && (Target.this.look.get() != Look.CLASSIC || (Boolean)Target.this.colored.get() == false);
            }
        });
        this.roundHead.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)Target.this.head.get() != false && Target.this.look.get() == Look.CLASSIC;
            }
        });
    }

    private boolean gearRow(HudContext context) {
        return (Boolean)this.weapon.get(context) != false || (Boolean)this.armor.get(context) != false;
    }

    @Override
    public boolean visible(HudContext context) {
        return this.shown(context) != null;
    }

    private HudSnapshot.Target shown(HudContext context) {
        HudSnapshot.Target target = context.game.target;
        if (context.preview || this.tracked(context, target)) {
            return target;
        }
        return context.hud != null && context.hud.arrangingInChat(context.now) ? context.game.self : null;
    }

    private boolean tracked(HudContext context, HudSnapshot.Target target) {
        if (target == null || !target.visible) {
            return false;
        }
        Who shown = (Who)this.who.get(context);
        if (shown == Who.PLAYERS && !target.player || shown == Who.MOBS && target.player) {
            return false;
        }
        return context.now - context.hud.tracker().lastHitAt() <= (long)((Integer)this.seconds.get(context)).intValue() * 1000L;
    }

    @Override
    public int[] measure(HudContext context) {
        int gear = this.gearRow(context) ? 14 : 0;
        Look shownLook = (Look)this.look.get(context);
        int[] plate = this.plateSize(context, shownLook, gear);
        if (((Boolean)this.action.get(context)).booleanValue()) {
            plate[0] = plate[0] + 28;
            plate[1] = Math.max(plate[1], 24);
        }
        return plate;
    }

    private int[] plateSize(HudContext context, Look shownLook, int gear) {
        if (shownLook == Look.CARD) {
            return new int[]{(Boolean)this.head.get(context) != false ? 150 : 108, 46 + gear};
        }
        if (shownLook == Look.RING) {
            HudSnapshot.Target target = this.shown(context);
            String name = target == null || Target.masked(context, target) ? Lang.tr("hud.target.player") : target.name;
            float text = Math.max(64.0f, Math.max(Plates.labelWidth(context, name, 8.0f, true), (float)(this.ringItems(context, target) * 10)));
            int face = (Boolean)this.head.get(context) != false ? 29 : 0;
            return new int[]{Math.round((float)(6 + face) + text + 5.0f + 24.0f + 6.0f), 36};
        }
        if (shownLook == Look.COMPACT) {
            return new int[]{(Boolean)this.head.get(context) != false ? 120 : 100, 22};
        }
        return new int[]{(Boolean)this.head.get(context) != false ? 132 : 96, 40 + gear};
    }

    @Override
    public void draw(HudContext context, int fullWidth, int fullHeight) {
        int width;
        HudSnapshot.Target target = this.shown(context);
        Look shownLook = (Look)this.look.get(context);
        boolean acting = (Boolean)this.action.get(context);
        int n = width = acting ? fullWidth - 24 - 4 : fullWidth;
        int height = acting ? this.plateSize(context, shownLook, this.gearRow(context) ? 14 : 0)[1] : fullHeight;
        this.plate(context, shownLook, width, height);
        if (target == null) {
            return;
        }
        if (acting) {
            this.action(context, target, width + 4, Math.max(0.0f, (float)(height - 24) / 2.0f));
        }
        this.motion.follow(target, context.now, context.preview);
        if (this.motion.hitAt() == context.now && ((Boolean)this.sparks.get(context)).booleanValue() && !context.preview) {
            this.burst.hit(context.now, this.motion.trail(), this.motion.bar());
        }
        boolean masked = Target.masked(context, target);
        if (shownLook == Look.RING) {
            this.drawRing(context, target, masked, width, height);
        } else if (shownLook == Look.CARD) {
            this.drawCard(context, target, masked, width);
        } else if (shownLook == Look.COMPACT) {
            this.drawCompact(context, target, masked, width);
        } else {
            this.drawClassic(context, target, masked, width, shownLook == Look.NEON);
        }
    }

    private void plate(HudContext context, Look shownLook, int width, int height) {
        float radius;
        if (shownLook == Look.CLASSIC) {
            context.theme.modulePlate(context.canvas, 0, 0, width, height, context.style);
            return;
        }
        boolean round = context.theme.roundedCorners();
        float f = round ? (shownLook == Look.COMPACT || shownLook == Look.RING ? 6.0f : 8.0f) : (radius = 0.0f);
        if (shownLook == Look.NEON) {
            int glow = this.barColor(context, 0.0f);
            Gfx.shadow(context.canvas, 0.0f, 0.0f, width, height, radius, 6.0f, Plates.alpha(glow, 0.55f));
            Gfx.roundRect(context.canvas, 0.0f, 0.0f, width, height, radius, -536146928);
            Gfx.outline(context.canvas, 0.0f, 0.0f, width, height, radius, 1.0f, Plates.alpha(glow, 0.9f));
            return;
        }
        Gfx.shadow(context.canvas, 0.0f, 1.0f, width, height, radius, 5.0f, 0x55000000);
        Gfx.roundRect(context.canvas, 0.0f, 0.0f, width, height, radius, shownLook == Look.CARD ? -434891495 : -652995303);
        Gfx.outline(context.canvas, 0.0f, 0.0f, width, height, radius, 1.0f, 0x24FFFFFF);
    }

    private void drawClassic(HudContext context, HudSnapshot.Target target, boolean masked, int width, boolean neon) {
        int pad = 5;
        float x = pad;
        if (((Boolean)this.head.get(context)).booleanValue()) {
            boolean round = neon || (Boolean)this.roundHead.get(context) != false;
            this.face(context, target, masked, pad, pad, 30, round ? 7.5f : 0.0f);
            this.flash(context, pad, pad, 30.0f, round ? 7.5f : 0.0f);
            x = pad + 30 + 6;
        }
        float textWidth = (float)width - x - (float)pad;
        String name = masked ? Lang.tr("hud.target.player") : target.name;
        float chip = this.odds(context, target, width - pad, pad, false);
        context.theme.label(context.canvas, Plates.fit(context, name, 8.0f, true, textWidth - chip), x, (float)pad + 1.0f, 8.0f, true, context.style.textColor);
        this.healthText(context, target, x, (float)pad + 12.0f);
        float fraction = this.motion.bar();
        int barY = 40 - pad - 5;
        if (neon || !((Boolean)this.colored.get(context)).booleanValue() && !"solid".equals(this.colorMode.get(context))) {
            this.gradientBar(context, x, barY, textWidth, 4.0f, neon ? 2.0f : 0.0f);
        } else {
            int tone = (Boolean)this.colored.get(context) != false ? Wear.color(fraction) : this.solid(context);
            context.theme.meter(context.canvas, Math.round(x), barY, Math.round(textWidth), 4, fraction, this.trail(context), tone, Plates.alpha(tone, 0.45f));
        }
        this.burst.draw(context, x, (float)barY + 2.0f, textWidth);
        if (this.gearRow(context)) {
            this.gear(context, target, pad, 38);
        }
    }

    private void drawCard(HudContext context, HudSnapshot.Target target, boolean masked, int width) {
        int pad = 6;
        float x = pad;
        if (((Boolean)this.head.get(context)).booleanValue()) {
            this.face(context, target, masked, pad, pad, 34, 9.714286f);
            this.flash(context, pad, pad, 34.0f, 9.714286f);
            x = pad + 34 + 8;
        }
        float textWidth = (float)width - x - (float)pad;
        String name = masked ? Lang.tr("hud.target.player") : target.name;
        float chip = this.odds(context, target, width - pad, pad, true);
        context.theme.label(context.canvas, Plates.fit(context, name, 9.0f, true, textWidth - chip), x, pad, 9.0f, true, -1);
        this.healthText(context, target, x, (float)pad + 13.0f);
        float barY = (float)(46 - pad) - 7.0f;
        this.gradientBar(context, x, barY, textWidth, 6.0f, context.theme.roundedCorners() ? 3.0f : 0.0f);
        this.burst.draw(context, x, barY + 3.0f, textWidth);
        if (this.gearRow(context)) {
            this.gear(context, target, pad, 44);
        }
    }

    private void drawCompact(HudContext context, HudSnapshot.Target target, boolean masked, int width) {
        int pad = 3;
        float x = pad;
        if (((Boolean)this.head.get(context)).booleanValue()) {
            this.face(context, target, masked, pad, pad, 16, 5.3333335f);
            this.flash(context, pad, pad, 16.0f, 5.3333335f);
            x = pad + 16 + 4;
        }
        float textWidth = (float)width - x - (float)pad - 1.0f;
        String name = masked ? Lang.tr("hud.target.player") : target.name;
        String health = Target.number(this.motion.number());
        float healthWidth = Plates.labelWidth(context, health, 7.0f, true);
        context.theme.label(context.canvas, Plates.fit(context, name, 7.0f, true, textWidth - healthWidth - 4.0f), x, (float)pad + 1.0f, 7.0f, true, -1);
        context.theme.label(context.canvas, health, x + textWidth - healthWidth, (float)pad + 1.0f, 7.0f, true, this.barColor(context, this.motion.bar()));
        float barY = (float)(22 - pad) - 4.0f;
        this.gradientBar(context, x, barY, textWidth, 3.0f, context.theme.roundedCorners() ? 1.5f : 0.0f);
        this.burst.draw(context, x, barY + 1.5f, textWidth);
    }

    private void drawRing(HudContext context, HudSnapshot.Target target, boolean masked, int width, int height) {
        int pad = 6;
        float x = pad;
        if (((Boolean)this.head.get(context)).booleanValue()) {
            int faceY = (height - 22) / 2;
            this.face(context, target, masked, pad, faceY, 22, 5.5f);
            this.flash(context, pad, faceY, 22.0f, 5.5f);
            x = pad + 22 + 7;
        }
        String name = masked ? Lang.tr("hud.target.player") : target.name;
        float ringLeft = width - pad - 24;
        float textWidth = ringLeft - 5.0f - x;
        boolean items = this.ringItems(context, target) > 0;
        float nameY = items ? (float)height / 2.0f - 10.0f : ((float)height - 9.6f) / 2.0f;
        float chip = this.odds(context, target, ringLeft - 4.0f, 3.0f, false);
        context.theme.label(context.canvas, Plates.fit(context, name, 8.0f, true, textWidth - chip), x, nameY, 8.0f, true, -1);
        if (items) {
            this.ringGear(context, target, x, (float)height / 2.0f + 1.0f);
        }
        float cx = ringLeft + 12.0f;
        float cy = (float)height / 2.0f;
        float radius = 10.8f;
        int tone = this.barColor(context, 0.0f);
        this.ring(context, cx, cy, radius, 1.0f, Plates.alpha(tone, 0.2f));
        if (this.trail(context) > this.motion.bar()) {
            this.ring(context, cx, cy, radius, this.trail(context), Plates.alpha(-1, 0.35f));
        }
        this.ring(context, cx, cy, radius, this.motion.bar(), tone);
        this.rolling.follow(Math.round(this.motion.number()), context.now, context.preview);
        this.rolling.draw(context, cx, cy - 4.2000003f, 7.0f, -1);
        this.burst.draw(context, cx - 12.0f, cy - 12.0f, 24.0f);
    }

    private void action(HudContext context, HudSnapshot.Target target, float x, float y) {
        HudSnapshot.Item item = target.using;
        if (target.useKind == null || item == null) {
            return;
        }
        float progress = Charge.use(target.useKind, target.useTicks, target.useDuration);
        float size = 24.0f;
        float cx = x + size / 2.0f;
        float cy = y + size / 2.0f;
        boolean round = context.theme.roundedCorners();
        Gfx.shadow(context.canvas, x, y + 1.0f, size, size, round ? size / 2.0f : 0.0f, 4.0f, 0x55000000);
        Gfx.roundRect(context.canvas, x, y, size, size, round ? size / 2.0f : 0.0f, -652995303);
        int tone = this.barColor(context, 0.0f);
        float radius = size / 2.0f - 2.0f;
        Target.arc(context, cx, cy, radius, 1.0f, Plates.alpha(tone, 0.2f));
        Target.arc(context, cx, cy, radius, progress < 0.0f ? 1.0f : progress, tone);
        int left = Math.round(cx - 6.0f);
        int top = Math.round(cy - 6.0f);
        Plates.item(context, Plates.stack(context, item), item.name, left, top, 12);
    }

    private static void arc(HudContext context, float cx, float cy, float radius, float fraction, int argb) {
        int lit = Math.round(48.0f * Math.max(0.0f, Math.min(1.0f, fraction)));
        float dot = 2.0f;
        for (int i = 0; i < lit; ++i) {
            double angle = Math.PI * 2 * (double)i / 48.0;
            float px = cx + (float)Math.sin(angle) * radius;
            float py = cy - (float)Math.cos(angle) * radius;
            Gfx.roundRect(context.canvas, px - dot / 2.0f, py - dot / 2.0f, dot, dot, dot / 2.0f, argb);
        }
    }

    private void ring(HudContext context, float cx, float cy, float radius, float fraction, int argb) {
        int lit = Math.round(72.0f * Math.max(0.0f, Math.min(1.0f, fraction)));
        float dot = 2.4f;
        for (int i = 0; i < lit; ++i) {
            double angle = Math.PI * 2 * (double)i / 72.0;
            float px = cx + (float)Math.sin(angle) * radius;
            float py = cy - (float)Math.cos(angle) * radius;
            Gfx.roundRect(context.canvas, px - dot / 2.0f, py - dot / 2.0f, dot, dot, dot / 2.0f, argb);
        }
    }

    private int ringItems(HudContext context, HudSnapshot.Target target) {
        int count;
        if (target == null) {
            return 0;
        }
        int n = count = (Boolean)this.weapon.get(context) != false && target.held != null ? 1 : 0;
        if (((Boolean)this.armor.get(context)).booleanValue()) {
            for (HudSnapshot.Item piece : target.armor) {
                if (piece == null) continue;
                ++count;
            }
        }
        return count;
    }

    private void ringGear(HudContext context, HudSnapshot.Target target, float x, float y) {
        float at = x;
        if (((Boolean)this.weapon.get(context)).booleanValue() && target.held != null) {
            Target.ringItem(context, target.held, at, y);
            at += 10.0f;
        }
        if (!((Boolean)this.armor.get(context)).booleanValue()) {
            return;
        }
        for (HudSnapshot.Item piece : target.armor) {
            if (piece == null) continue;
            Target.ringItem(context, piece, at, y);
            at += 10.0f;
        }
    }

    private static void ringItem(HudContext context, HudSnapshot.Item item, float x, float y) {
        Plates.item(context, item.stack, item.name, Math.round(x), Math.round(y), 9);
        if (!item.damageable() || item.damage <= 0) {
            return;
        }
        float left = (float)item.durability() / (float)item.maxDamage;
        float barWidth = 6.75f;
        float barX = x + (9.0f - barWidth) / 2.0f;
        float barY = y + 9.0f + 0.5f;
        Gfx.rect(context.canvas, barX, barY, barWidth, 1.5f, -936562630);
        Gfx.rect(context.canvas, barX, barY, barWidth * left, 1.5f, Wear.color(left));
    }

    private void healthText(HudContext context, HudSnapshot.Target target, float x, float y) {
        String health = Target.number(this.motion.number());
        String max = " / " + Target.number(target.maxHealth);
        context.theme.label(context.canvas, "HP ", x, y, 7.0f, false, Plates.muted(context));
        float hx = x + Plates.labelWidth(context, "HP ", 7.0f, false);
        context.theme.label(context.canvas, health, hx, y, 7.0f, true, context.style.textColor);
        context.theme.label(context.canvas, max, hx + Plates.labelWidth(context, health, 7.0f, true), y, 7.0f, false, Plates.muted(context));
    }

    private static String number(float value) {
        return String.format(Locale.ROOT, "%.1f", Float.valueOf(value)).replace('.', ',');
    }

    private int solid(HudContext context) {
        return "solid".equals(this.colorMode.get(context)) && (Integer)this.color.get(context) == -10566067 ? context.theme.accentColor() | 0xFF000000 : (Integer)this.color.get(context) | 0xFF000000;
    }

    private int barColor(HudContext context, float t) {
        return Palette.pick((String)this.colorMode.get(context), this.solid(context), (Integer)this.color2.get(context) | 0xFF000000, t, context.now) | 0xFF000000;
    }

    private float trail(HudContext context) {
        return (Boolean)this.chip.get(context) != false ? this.motion.trail() : this.motion.bar();
    }

    private void gradientBar(HudContext context, float x, float y, float width, float height, float radius) {
        float left;
        float right;
        float filled;
        float fraction = this.motion.bar();
        float trail = this.trail(context);
        Gfx.roundRect(context.canvas, x, y, width, height, radius, 0x66000000);
        if (trail > fraction) {
            Gfx.roundRect(context.canvas, x, y, width * trail, height, radius, Plates.alpha(-1, 0.35f));
        }
        if ((filled = width * fraction) <= 0.5f) {
            return;
        }
        if ("solid".equals(this.colorMode.get(context))) {
            Gfx.roundRect(context.canvas, x, y, filled, height, radius, this.barColor(context, 0.0f));
            return;
        }
        float slice = width / 24.0f;
        for (int i = 0; i < 24 && !((right = Math.min(x + filled, (left = x + (float)i * slice) + slice)) <= left); ++i) {
            Gfx.rect(context.canvas, left, y, right - left + 0.01f, height, this.barColor(context, (float)i / 24.0f));
        }
    }

    private void flash(HudContext context, float x, float y, float size, float radius) {
        if (this.look.get(context) == Look.CLASSIC && !((Boolean)this.sparks.get(context)).booleanValue()) {
            return;
        }
        long since = context.now - this.motion.hitAt();
        if (context.preview || this.motion.hitAt() < 0L || since < 0L || since > 260L) {
            return;
        }
        float k = 1.0f - (float)since / 260.0f;
        Gfx.roundRect(context.canvas, x, y, size, size, radius, Plates.alpha(-38050, 0.5f * k));
    }

    private float odds(HudContext context, HudSnapshot.Target target, float right, float top, boolean large) {
        String text;
        boolean even;
        if (!((Boolean)this.odds.get(context)).booleanValue() || context.game.health < 0.0f || target == context.game.self) {
            return 0.0f;
        }
        float lead = context.game.health - target.health;
        boolean bl = even = Math.abs(lead) < 0.5f;
        String string = even ? "=" : (text = (lead > 0.0f ? "+" : "-") + Target.number(Math.abs(lead)));
        int tone = even ? -11170 : (lead > 0.0f ? -10566067 : -38050);
        float size = large ? 7.0f : 6.5f;
        float textWidth = Plates.labelWidth(context, text, size, true);
        float chipWidth = textWidth + 6.0f;
        float chipHeight = size + 3.0f;
        float left = right - chipWidth;
        Gfx.roundRect(context.canvas, left, top, chipWidth, chipHeight, context.theme.roundedCorners() ? chipHeight / 2.0f : 0.0f, Plates.alpha(tone, 0.22f));
        context.theme.label(context.canvas, text, left + 3.0f, top + 1.0f, size, true, tone);
        return chipWidth + 3.0f;
    }

    private static boolean masked(HudContext context, HudSnapshot.Target target) {
        if (context.preview) {
            return false;
        }
        if (target == context.game.self) {
            return PlayTweaks.streamerHides(context.hud, "ownName") || PlayTweaks.streamerHides(context.hud, "target");
        }
        return target.player && PlayTweaks.streamerHides(context.hud, "target");
    }

    private void gear(HudContext context, HudSnapshot.Target target, int x, int y) {
        int at = x;
        if (((Boolean)this.weapon.get(context)).booleanValue() && target.held != null) {
            Plates.item(context, target.held.stack, target.held.name, at, y, 12);
            at += 14;
        }
        if (!((Boolean)this.armor.get(context)).booleanValue()) {
            return;
        }
        for (HudSnapshot.Item piece : target.armor) {
            if (piece == null) continue;
            Plates.item(context, piece.stack, piece.name, at, y, 12);
            at += 14;
        }
    }

    private void face(HudContext context, HudSnapshot.Target target, boolean masked, int x, int y, int size, float radius) {
        if (!masked && target.player && radius > 0.0f && Heads.drawRounded(context.canvas, target.name, x, y, size, radius)) {
            return;
        }
        if (!masked && target.skin != null && context.canvas.face(target.skin, x, y, size)) {
            return;
        }
        context.theme.keyTile(context.canvas, x, y, size, size, false, context.style);
        if (!masked && this.entityHead(context, target, x, y, size)) {
            return;
        }
        String shown = masked ? "?" : target.name;
        String initial = shown.isEmpty() ? "?" : shown.substring(0, 1).toUpperCase(Locale.ROOT);
        float letter = (float)size * 14.0f / 30.0f;
        float w = Plates.labelWidth(context, initial, letter, true);
        context.theme.label(context.canvas, initial, (float)x + ((float)size - w) / 2.0f, (float)y + ((float)size - letter * 1.2f) / 2.0f, letter, true, context.theme.accentColor() | 0xFF000000);
    }

    private boolean entityHead(HudContext context, HudSnapshot.Target target, int x, int y, int size) {
        if (target.entity == null || target.id == this.brokenHeadId && target.name.equals(this.brokenHeadName)) {
            return false;
        }
        try {
            return context.canvas.entityHead(target.entity, x, y, size);
        }
        catch (Throwable error) {
            this.brokenHeadId = target.id;
            this.brokenHeadName = target.name;
            return false;
        }
    }

    static enum Who implements Labeled
    {
        ALL("\u0412\u0441\u0435\u0445"),
        PLAYERS("\u0422\u043e\u043b\u044c\u043a\u043e \u0438\u0433\u0440\u043e\u043a\u043e\u0432"),
        MOBS("\u0422\u043e\u043b\u044c\u043a\u043e \u043c\u043e\u0431\u043e\u0432");

        private final String label;

        private Who(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }

    static enum Look implements Labeled
    {
        CLASSIC("\u041a\u043b\u0430\u0441\u0441\u0438\u043a\u0430", false),
        CARD("\u041a\u0430\u0440\u0442\u043e\u0447\u043a\u0430", true),
        NEON("\u041d\u0435\u043e\u043d", true),
        COMPACT("\u041a\u043e\u043c\u043f\u0430\u043a\u0442", true),
        RING("\u041a\u043e\u043b\u044c\u0446\u043e \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u044f", true);

        private final String label;
        private final boolean paid;

        private Look(String label, boolean paid) {
            this.label = label;
            this.paid = paid;
        }

        @Override
        public String label() {
            return this.label;
        }

        @Override
        public boolean plus() {
            return this.paid;
        }
    }

    static final class HealthMotion {
        private static final float FRACTION_EPSILON = 0.001f;
        private static final float NUMBER_EPSILON = 0.05f;
        private float bar;
        private float trail;
        private float number;
        private float aimed;
        private long trailFrom;
        private long lastAt = -1L;
        private long hitAt = -1L;
        private int shownId;
        private String shownName;

        HealthMotion() {
        }

        void follow(HudSnapshot.Target target, long now, boolean instant) {
            boolean same;
            float fraction = Math.min(1.0f, target.health / target.maxHealth);
            long elapsed = now - this.lastAt;
            boolean bl = same = this.lastAt >= 0L && target.id == this.shownId && target.name.equals(this.shownName);
            if (instant || !same || elapsed < 0L || elapsed > 1000L) {
                this.bar = fraction;
                this.trail = fraction;
                this.number = target.health;
                this.trailFrom = now;
                if (!same) {
                    this.hitAt = -1L;
                }
            } else {
                if (fraction < this.aimed - 0.001f) {
                    this.trailFrom = now + 450L;
                    this.hitAt = now;
                }
                this.bar = HealthMotion.approach(this.bar, fraction, elapsed, 90.0f, 0.001f);
                this.number = HealthMotion.approach(this.number, target.health, elapsed, 90.0f, 0.05f);
                if (now >= this.trailFrom) {
                    this.trail = HealthMotion.approach(this.trail, this.bar, elapsed, 140.0f, 0.001f);
                }
                this.trail = Math.max(this.trail, this.bar);
            }
            this.aimed = fraction;
            this.shownId = target.id;
            this.shownName = target.name;
            this.lastAt = now;
        }

        float bar() {
            return this.bar;
        }

        float trail() {
            return this.trail;
        }

        float number() {
            return this.number;
        }

        long hitAt() {
            return this.hitAt;
        }

        private static float approach(float shown, float target, long elapsed, float millis, float epsilon) {
            if (elapsed <= 0L) {
                return shown;
            }
            float next = shown + (target - shown) * (1.0f - (float)Math.exp((float)(-elapsed) / millis));
            return Math.abs(target - next) < epsilon ? target : next;
        }
    }
}

