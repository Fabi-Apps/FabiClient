/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.io.File;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.hud.visual.moments.Moments;
import net.millida.core.hud.visual.moments.SessionCard;
import net.millida.core.hud.visual.moments.SessionLog;
import net.millida.core.hud.visual.photo.PhotoFolder;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="session_card", name="\u041e\u0442\u043a\u0440\u044b\u0442\u043a\u0430 \u0441\u0435\u0441\u0441\u0438\u0438", description="\u0427\u0430\u0441\u044b \u0432 \u0438\u0433\u0440\u0435, \u0441\u0435\u0440\u0432\u0435\u0440, \u0434\u0440\u0443\u0433 \u0438 \u043b\u0443\u0447\u0448\u0438\u0435 \u043a\u0430\u0434\u0440\u044b \u0432 \u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0435 9:16 \u0434\u043b\u044f \u0438\u0441\u0442\u043e\u0440\u0438\u0439", category=HudCategory.CAMERA, group=HudGroup.VISUALS)
public final class SessionPostcard
extends Visual {
    final BoolSetting auto = this.bool("auto", "\u0421\u043e\u0431\u0438\u0440\u0430\u0442\u044c \u043f\u0440\u0438 \u0432\u044b\u0445\u043e\u0434\u0435 \u0438\u0437 \u043c\u0438\u0440\u0430", true);
    final IntSetting minimum = this.slider("minimum", "\u0415\u0441\u043b\u0438 \u0438\u0433\u0440\u0430\u043b \u043d\u0435 \u043c\u0435\u043d\u044c\u0448\u0435", 5, 60, 5, 10, " \u043c\u0438\u043d");
    final KeySetting make = this.key("make", "\u0421\u043e\u0431\u0440\u0430\u0442\u044c \u0441\u0435\u0439\u0447\u0430\u0441");
    final ColorSetting accent = this.tint("accent", "\u0410\u043a\u0446\u0435\u043d\u0442", -10566067);
    private final ConcurrentLinkedQueue<Object[]> results = new ConcurrentLinkedQueue();
    private boolean inWorld;
    private long madeFor = Long.MIN_VALUE;
    private boolean making;

    @Subscribe
    void tick(TickEvent event) {
        HudSnapshot game = event.game;
        SessionLog log = SessionLog.client();
        log.observe(game, event.now);
        Moments.observe(game, event.now);
        if (this.inWorld && !game.inWorld && ((Boolean)this.auto.get()).booleanValue()) {
            SessionLog.Summary summary = log.summary();
            if (summary.playedMs >= (long)((Integer)this.minimum.get()).intValue() * 60000L && log.changedAt() != this.madeFor) {
                this.start(log);
            }
        }
        this.inWorld = game.inWorld;
        this.drain();
        PhotoFolder.poll(HudHooks.hud(), game, event.now, false);
    }

    @Override
    public File folder() {
        return PhotoFolder.folder();
    }

    @Override
    public void keyPressed(String optionId) {
        if (this.make.option().id.equals(optionId)) {
            this.start(SessionLog.client());
        }
    }

    private void start(SessionLog log) {
        if (this.making) {
            return;
        }
        this.making = true;
        this.madeFor = log.changedAt();
        SessionCard.make(log.summary(), Moments.spread(6), (Integer)this.accent.get(), new SessionCard.Done(){

            @Override
            public void done(File card, String error) {
                SessionPostcard.this.results.add(new Object[]{card, error});
            }
        });
    }

    private void drain() {
        Object[] result;
        Hud hud = HudHooks.hud();
        while ((result = this.results.poll()) != null) {
            this.making = false;
            if (hud == null) continue;
            File card = (File)result[0];
            if (card != null) {
                PhotoFolder.offer(System.currentTimeMillis());
                hud.feed().post(57722, Lang.or("module.session_card.saved_open", "\u041e\u0442\u043a\u0440\u044b\u0442\u043a\u0430 \u0433\u043e\u0442\u043e\u0432\u0430 \u00b7 {0}: \u043e\u0442\u043a\u0440\u044b\u0442\u044c \u043f\u0430\u043f\u043a\u0443").replace("{0}", "O"), card.getAbsolutePath(), true);
                continue;
            }
            if (HudHooks.logger() != null) {
                HudHooks.logger().warn("FabiClient session card was not made: " + result[1]);
            }
            hud.feed().post(57633, Lang.or("module.session_card.failed", "\u041e\u0442\u043a\u0440\u044b\u0442\u043a\u0430 \u043d\u0435 \u0441\u043e\u0431\u0440\u0430\u043b\u0430\u0441\u044c"), Lang.or("module.session_card.failed_hint", "\u041f\u0440\u043e\u0432\u0435\u0440\u044c\u0442\u0435 \u043c\u0435\u0441\u0442\u043e \u043d\u0430 \u0434\u0438\u0441\u043a\u0435 \u0438 \u043f\u043e\u043f\u0440\u043e\u0431\u0443\u0439\u0442\u0435 \u0435\u0449\u0451 \u0440\u0430\u0437"), false);
        }
    }
}

