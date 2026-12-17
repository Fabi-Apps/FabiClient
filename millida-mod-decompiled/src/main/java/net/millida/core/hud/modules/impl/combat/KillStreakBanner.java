/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.fight.KillStreak;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.EffectSounds;

@ModuleInfo(id="kill_streak", name="\u0421\u0435\u0440\u0438\u044f \u0443\u0431\u0438\u0439\u0441\u0442\u0432", description="\u0411\u0430\u043d\u043d\u0435\u0440 Double, Triple, Ultra kill \u0437\u0430 \u0443\u0431\u0438\u0439\u0441\u0442\u0432\u0430 \u043f\u043e\u0434\u0440\u044f\u0434 \u0438 \u0437\u0432\u0443\u043a, \u0440\u0430\u0441\u0442\u0443\u0449\u0438\u0439 \u043f\u043e \u0442\u043e\u043d\u0443", category=HudCategory.PVP, group=HudGroup.HUD, cosmetic=true)
public final class KillStreakBanner
extends HudModule {
    static final long POP_MS = 260L;
    static final long FADE_MS = 500L;
    static final float TITLE_SIZE = 15.0f;
    static final float COUNT_SIZE = 8.0f;
    static final float SOUND_VOLUME = 0.8f;
    static final int[] TONES = new int[]{-1, -1, -11170, -24765, -38050, -4748033};
    static final String[] RUSSIAN = new String[]{"", "\u0414\u0432\u043e\u0439\u043d\u043e\u0435 \u0443\u0431\u0438\u0439\u0441\u0442\u0432\u043e", "\u0422\u0440\u043e\u0439\u043d\u043e\u0435 \u0443\u0431\u0438\u0439\u0441\u0442\u0432\u043e", "\u0423\u043b\u044c\u0442\u0440\u0430-\u0443\u0431\u0438\u0439\u0441\u0442\u0432\u043e", "\u0411\u043e\u0439\u043d\u044f", "\u041d\u0435\u0443\u0434\u0435\u0440\u0436\u0438\u043c"};
    private final IntSetting window = this.slider("window", "\u041e\u043a\u043d\u043e \u0441\u0435\u0440\u0438\u0438", 2, 20, 1, 8, " \u0441");
    private final IntSetting hold = this.slider("hold", "\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c", 1, 6, 1, 3, " \u0441");
    private final IntSetting top = this.slider("top", "\u0412\u044b\u0441\u043e\u0442\u0430", 5, 45, 1, 22, "%");
    private final BoolSetting mobs = this.bool("mobs", "\u0418 \u043c\u043e\u0431\u044b", false);
    private final ChoiceSetting sound = this.choice("sound", "\u0417\u0432\u0443\u043a", "none", EffectSounds.killChoices());
    private final BoolSetting rising = this.bool("rising", "\u0422\u043e\u043d \u0440\u0430\u0441\u0442\u0451\u0442 \u043f\u043e \u0441\u0435\u0440\u0438\u0438", true);
    private final KillStreak streak = new KillStreak();
    private int shownStreak;
    private long shownAt = Long.MIN_VALUE;

    public KillStreakBanner() {
        this.rising.visibleWhen(() -> !"none".equals(this.sound.get()));
    }

    @Subscribe
    void tick(TickEvent event) {
        Hud hud = HudHooks.hud();
        int run = this.streak.observe(event.game, hud == null ? null : hud.hits().lastKill(), (Boolean)this.mobs.get(), (long)((Integer)this.window.get()).intValue() * 1000L, event.now);
        if (run <= 0) {
            return;
        }
        if (!"none".equals(this.sound.get())) {
            EffectSounds.kill((String)this.sound.get(), 0.8f, (Boolean)this.rising.get() != false ? KillStreak.pitch(run) : 1.0f);
        }
        if (KillStreak.level(run) > 0) {
            this.shownStreak = run;
            this.shownAt = event.now;
        }
    }

    public static String title(int level) {
        int clamped = Math.max(1, Math.min(5, level));
        return Lang.or("hud.kill_streak.level" + clamped, RUSSIAN[clamped]);
    }

    static float pop(long age) {
        return age < 0L ? 0.0f : Math.min(1.0f, (float)age / 260.0f);
    }

    static float fade(long age, long holdMs) {
        if (age < 0L || age > holdMs) {
            return 0.0f;
        }
        long left = holdMs - age;
        return left >= 500L ? 1.0f : (float)left / 500.0f;
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        long age;
        int run = context.preview ? 3 : this.shownStreak;
        long l = age = context.preview ? 260L : context.now - this.shownAt;
        if (!context.preview && (this.shownAt == Long.MIN_VALUE || context.game.screenOpen)) {
            return;
        }
        float fade = context.preview ? 1.0f : KillStreakBanner.fade(age, (long)((Integer)this.hold.get(context)).intValue() * 1000L);
        int level = KillStreak.level(run);
        if (fade <= 0.0f || level <= 0) {
            return;
        }
        String title = KillStreakBanner.title(level);
        String count = "x" + run;
        float grow = 1.0f + 0.5f * (1.0f - FxEase.outCubic(KillStreakBanner.pop(age)));
        float size = 15.0f * grow;
        int tone = Math.round(255.0f * fade) << 24 | TONES[level] & 0xFFFFFF;
        float titleWidth = Plates.labelWidth(context, title, size, true);
        float cx = (float)width / 2.0f;
        float cy = (float)(height * (Integer)this.top.get(context)) / 100.0f;
        context.theme.label(context.canvas, title, cx - titleWidth / 2.0f, cy, size, true, tone);
        float countWidth = Plates.labelWidth(context, count, 8.0f, true);
        context.theme.label(context.canvas, count, cx - countWidth / 2.0f, cy + size * 1.25f, 8.0f, true, Math.round(200.0f * fade) << 24 | 0xEDEFEE);
    }
}

