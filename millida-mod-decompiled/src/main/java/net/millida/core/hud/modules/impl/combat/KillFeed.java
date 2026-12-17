/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.fight.KillLog;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.TextSetting;
import net.millida.core.hud.theme.Curves;
import net.millida.core.hud.visual.budget.EffectBudget;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.EffectSounds;

@ModuleInfo(id="kill_feed", name="\u041b\u0435\u043d\u0442\u0430 \u0443\u0431\u0438\u0439\u0441\u0442\u0432", description="\u0412\u0430\u0448\u0438 \u0443\u0431\u0438\u0439\u0441\u0442\u0432\u0430 \u0432 \u0443\u0433\u043b\u0443 \u044d\u043a\u0440\u0430\u043d\u0430 \u0432 \u0441\u0442\u0438\u043b\u0435 \u0448\u0443\u0442\u0435\u0440\u043e\u0432: \u043e\u0440\u0443\u0436\u0438\u0435, \u0436\u0435\u0440\u0442\u0432\u0430 \u0438 \u0441\u0435\u0440\u0438\u0438", category=HudCategory.PVP, group=HudGroup.HUD, capability="kill_feed", at={Anchor.TOP_RIGHT}, x=-4, y=40)
public final class KillFeed
extends HudModule {
    public static final String ISLAND_OPTION = "island";
    public static final long ANNOUNCE_MS = 2600L;
    static final int ICON = 12;
    static final int ROW = 14;
    static final int ROW_GAP = 2;
    static final int PAD = 4;
    static final int SPACE = 3;
    static final long SLIDE_MS = 220L;
    static final long FADE_MS = 450L;
    static final long POP_MS = 220L;
    static final float POP = 0.25f;
    static final float SETTLE_MS = 90.0f;
    static final float SOUND_VOLUME = 0.8f;
    static final int MAX_TEXT = 32;
    static final String[] TEXT_OPTIONS = new String[]{"text2", "text3", "text4", "textMore"};
    static final String[] TEXT_KEYS = new String[]{"hud.kill_feed.streak2", "hud.kill_feed.streak3", "hud.kill_feed.streak4", "hud.kill_feed.streak_more"};
    private final IntSetting rows = this.slider("rows", "\u0421\u0442\u0440\u043e\u043a", 1, 8, 1, 5, "");
    private final IntSetting seconds = this.slider("seconds", "\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u0434\u0435\u0440\u0436\u0430\u0442\u044c", 3, 15, 1, 6, " \u0441");
    private final BoolSetting icons = this.bool("icons", "\u0418\u043a\u043e\u043d\u043a\u0430 \u043e\u0440\u0443\u0436\u0438\u044f", true);
    private final BoolSetting mobs = this.bool("mobs", "\u0418 \u043c\u043e\u0431\u044b", false);
    private final IntSetting streakSeconds = this.slider("streakSeconds", "\u041e\u043a\u043d\u043e \u0441\u0435\u0440\u0438\u0438", 2, 20, 1, 8, " \u0441");
    private final TextSetting text2 = this.text(TEXT_OPTIONS[0], "\u0422\u0435\u043a\u0441\u0442 \u0434\u0432\u043e\u0439\u043d\u043e\u0433\u043e", 32);
    private final TextSetting text3 = this.text(TEXT_OPTIONS[1], "\u0422\u0435\u043a\u0441\u0442 \u0442\u0440\u043e\u0439\u043d\u043e\u0433\u043e", 32);
    private final TextSetting text4 = this.text(TEXT_OPTIONS[2], "\u0422\u0435\u043a\u0441\u0442 \u0447\u0435\u0442\u0432\u0435\u0440\u043d\u043e\u0433\u043e", 32);
    private final TextSetting textMore = this.text(TEXT_OPTIONS[3], "\u0422\u0435\u043a\u0441\u0442 \u0441\u0435\u0440\u0438\u0438 \u043e\u0442 \u043f\u044f\u0442\u0438", 32);
    private final BoolSetting island = this.bool("island", "\u0421\u0435\u0440\u0438\u044f \u043d\u0430 \u043e\u0441\u0442\u0440\u043e\u0432\u0435", true);
    private final ChoiceSetting sound = this.choice("sound", "\u0417\u0432\u0443\u043a", "none", EffectSounds.killChoices());
    private final Map<KillLog.Entry, Float> shownY = new IdentityHashMap<KillLog.Entry, Float>();
    private KillLog.Entry sounded;
    private long drawnAt = Long.MIN_VALUE;

    @Subscribe
    void tick(TickEvent event) {
        KillLog log = KillLog.client();
        log.configure((long)((Integer)this.streakSeconds.get()).intValue() * 1000L, (Boolean)this.mobs.get());
        Hud hud = HudHooks.hud();
        log.observe(event.game, hud == null ? null : hud.hits().lastKill(), event.now);
        KillLog.Entry newest = log.newest();
        if (newest != null && newest != this.sounded) {
            if (this.sounded != null || event.now - newest.at <= 2600L) {
                EffectSounds.kill((String)this.sound.get(), 0.8f);
            }
            this.sounded = newest;
        }
    }

    public static String streakText(ModuleState state, int streak) {
        if (streak < 2) {
            return "";
        }
        int index = Math.min(streak, TEXT_OPTIONS.length + 1) - 2;
        String own = state == null ? "" : state.text(TEXT_OPTIONS[index]);
        String text = own == null || own.trim().isEmpty() ? Lang.tr(TEXT_KEYS[index]) : own.trim();
        return text.replace("{0}", String.valueOf(streak));
    }

    public static KillLog.Entry islandStreak(long now) {
        if (!HudHooks.active("kill_feed") || !HudHooks.active("dynamic_island")) {
            return null;
        }
        ModuleState state = HudHooks.state("kill_feed");
        if (state == null || !state.bool(ISLAND_OPTION)) {
            return null;
        }
        KillLog.Entry newest = KillLog.client().newest();
        return newest != null && newest.streak >= 2 && now - newest.at >= 0L && now - newest.at <= 2600L ? newest : null;
    }

    private List<KillLog.Entry> entries(HudContext context) {
        if (context.preview && !context.game.inWorld) {
            ArrayList<KillLog.Entry> sample = new ArrayList<KillLog.Entry>();
            sample.add(KillLog.sample("Steve", "Notch", 2, context.now - 220L));
            sample.add(KillLog.sample("Steve", "Alex", 1, context.now - 880L));
            return sample;
        }
        return KillLog.client().recent(context.now, (long)((Integer)this.seconds.get(context)).intValue() * 1000L, (Integer)this.rows.get(context));
    }

    private KillLog.Entry announced(HudContext context, List<KillLog.Entry> list) {
        if (list.isEmpty()) {
            return null;
        }
        KillLog.Entry newest = list.get(0);
        long age = context.now - newest.at;
        return newest.streak >= 2 && (context.preview || age >= 0L && age <= 2600L) ? newest : null;
    }

    private static String killer(KillLog.Entry entry) {
        return entry.killer.isEmpty() ? Lang.tr("hud.kill_feed.you") : entry.killer;
    }

    private static String badge(KillLog.Entry entry) {
        return entry.streak >= 2 ? "x" + entry.streak : "";
    }

    private int rowWidth(HudContext context, KillLog.Entry entry) {
        int width = 4 + context.width(KillFeed.killer(entry)) + 3 + 12 + 3 + context.width(entry.victim) + 4;
        String badge = KillFeed.badge(entry);
        return badge.isEmpty() ? width : width + 3 + context.width(badge);
    }

    @Override
    public boolean visible(HudContext context) {
        return !this.entries(context).isEmpty();
    }

    @Override
    public int[] measure(HudContext context) {
        List<KillLog.Entry> list = this.entries(context);
        int width = 0;
        for (KillLog.Entry entry : list) {
            width = Math.max(width, this.rowWidth(context, entry));
        }
        KillLog.Entry streak = this.announced(context, list);
        int header = 0;
        if (streak != null) {
            width = Math.max(width, context.width(KillFeed.streakText(context.state, streak.streak)) + 8);
            header = 16;
        }
        int count = Math.max(1, list.size());
        return new int[]{Math.max(1, width), header + count * 14 + (count - 1) * 2};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        EffectBudget budget = EffectBudget.client();
        EffectBudget.Slot slot = budget.slot("kill_feed");
        boolean animated = context.preview || budget.quality(slot, context.now) != 0;
        long started = System.nanoTime();
        List<KillLog.Entry> list = this.entries(context);
        long keep = (long)((Integer)this.seconds.get(context)).intValue() * 1000L;
        float settle = this.settle(context.now);
        KillLog.Entry streak = this.announced(context, list);
        int top = 0;
        if (streak != null) {
            this.drawStreak(context, streak, width, animated);
            top = 16;
        }
        IdentityHashMap<KillLog.Entry, Float> next = new IdentityHashMap<KillLog.Entry, Float>();
        for (int i = 0; i < list.size(); ++i) {
            KillLog.Entry entry = list.get(i);
            float target = top + i * 16;
            Float was = this.shownY.get(entry);
            float y = !animated || was == null || context.preview ? target : was.floatValue() + (target - was.floatValue()) * settle;
            next.put(entry, Float.valueOf(y));
            this.drawRow(context, entry, width, Math.round(y), keep, animated);
        }
        this.shownY.clear();
        this.shownY.putAll(next);
        if (!context.preview) {
            slot.spent(System.nanoTime() - started, context.now);
        }
    }

    private float settle(long now) {
        long last = this.drawnAt;
        this.drawnAt = now;
        if (last == Long.MIN_VALUE || now <= last) {
            return 1.0f;
        }
        return 1.0f - (float)Math.exp((float)(-(now - last)) / 90.0f);
    }

    private void drawStreak(HudContext context, KillLog.Entry entry, int width, boolean animated) {
        float alpha;
        String text = KillFeed.streakText(context.state, entry.streak);
        int textWidth = context.width(text);
        float age = context.preview ? 220.0f : (float)(context.now - entry.at);
        float f = alpha = context.preview ? 1.0f : Math.min(1.0f, (2600.0f - age) / 450.0f);
        if (alpha <= 0.05f) {
            return;
        }
        float scale = animated ? 1.0f + 0.25f * (1.0f - Curves.easeOut(Curves.clamp01(age / 220.0f))) : 1.0f;
        float right = width - 4;
        float centreY = 7.0f;
        context.canvas.push();
        context.canvas.translate(right, centreY);
        context.canvas.scale(scale);
        context.text(text, -textWidth, -4, Plates.alpha(-11170, alpha));
        context.canvas.pop();
    }

    private void drawRow(HudContext context, KillLog.Entry entry, int width, int y, long keep, boolean animated) {
        float alpha;
        long age = context.preview ? 220L : context.now - entry.at;
        float f = alpha = context.preview ? 1.0f : Curves.clamp01((float)(keep - age) / 450.0f);
        if (alpha <= 0.05f) {
            return;
        }
        int rowWidth = this.rowWidth(context, entry);
        float slide = animated ? (1.0f - Curves.easeOut(Curves.clamp01((float)age / 220.0f))) * (float)(rowWidth + 4) + (1.0f - alpha) * 4.0f * 3.0f : 0.0f;
        int left = width - rowWidth + Math.round(slide);
        if (context.style.background) {
            context.canvas.fill(left, y, left + rowWidth, y + 14, Plates.alpha(context.style.backgroundColor, alpha));
        }
        int textY = y + 2 + 1;
        int x = left + 4;
        String killer = KillFeed.killer(entry);
        context.text(killer, x, textY, Plates.alpha(context.theme.accentColor() | 0xFF000000, alpha));
        x += context.width(killer) + 3;
        int iconY = y + 1;
        if (((Boolean)this.icons.get(context)).booleanValue() && entry.weapon != null && alpha >= 0.35f) {
            Plates.item(context, entry.weapon.stack, entry.weapon.name, x, iconY, 12);
        } else {
            KillFeed.sword(context, x, iconY, Plates.alpha(context.style.textColor, alpha));
        }
        int victimColor = entry.player ? context.style.textColor : Plates.muted(context);
        context.text(entry.victim, x += 15, textY, Plates.alpha(victimColor, alpha));
        String badge = KillFeed.badge(entry);
        if (!badge.isEmpty()) {
            context.text(badge, x += context.width(entry.victim) + 3, textY, Plates.alpha(-11170, alpha));
        }
    }

    static void sword(HudContext context, int x, int y, int argb) {
        for (int step = 0; step < 8; ++step) {
            int px = x + 3 + step;
            int py = y + 8 - step;
            context.canvas.fill(px, py, px + 1, py + 1, argb);
        }
        context.canvas.fill(x + 2, y + 7, x + 6, y + 8, argb);
        context.canvas.fill(x + 3, y + 6, x + 4, y + 10, argb);
        context.canvas.fill(x + 1, y + 10, x + 3, y + 11, argb);
    }
}

