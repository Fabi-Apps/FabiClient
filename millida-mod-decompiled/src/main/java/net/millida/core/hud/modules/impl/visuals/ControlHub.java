/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.PingMarks;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HubToasts;
import net.millida.core.hud.visual.ping.Pings;

@ModuleInfo(id="control_hub", name="Control Hub", description="Shift+Tab \u043e\u0442\u043a\u0440\u044b\u0432\u0430\u0435\u0442 \u043f\u043e\u0432\u0435\u0440\u0445 \u0438\u0433\u0440\u044b \u0447\u0430\u0441\u044b, \u0434\u043e\u043a \u043f\u0440\u0438\u043b\u043e\u0436\u0435\u043d\u0438\u0439 \u0438 \u043e\u043a\u043d\u0430; \u0437\u0430\u043a\u0440\u0435\u043f\u043b\u0451\u043d\u043d\u044b\u0435 \u043e\u043a\u043d\u0430 \u0432\u0438\u0434\u043d\u044b \u0432 \u0438\u0433\u0440\u0435", category=HudCategory.INFO, group=HudGroup.UTILITIES, enabled=true)
public final class ControlHub
extends HudModule {
    final KeySetting key = this.key("key", "\u041a\u043b\u0430\u0432\u0438\u0448\u0430 \u0445\u0430\u0431\u0430", Hub.DEFAULT_KEY);
    final ChoiceSetting modifier = this.choice("modifier", "\u0412\u043c\u0435\u0441\u0442\u0435 \u0441", "shift", "shift", "Shift", "ctrl", "Ctrl", "alt", "Alt", "none", "\u0411\u0435\u0437 \u0432\u0442\u043e\u0440\u043e\u0439 \u043a\u043b\u0430\u0432\u0438\u0448\u0438");
    final IntSetting dim = this.slider("dim", "\u0417\u0430\u0442\u0435\u043c\u043d\u0435\u043d\u0438\u0435 \u0438\u0433\u0440\u044b", 0, 90, 5, 55, "%");
    final IntSetting pinOpacity = this.slider("pin_opacity", "\u041d\u0435\u043f\u0440\u043e\u0437\u0440\u0430\u0447\u043d\u043e\u0441\u0442\u044c \u0437\u0430\u043a\u0440\u0435\u043f\u043b\u0451\u043d\u043d\u044b\u0445 \u043e\u043a\u043e\u043d", 30, 100, 5, 85, "%");
    final BoolSetting wheel = this.bool("wheel", "\u041a\u043e\u043b\u0435\u0441\u043e \u043c\u0435\u0442\u043e\u043a \u043d\u0430 \u0441\u0440\u0435\u0434\u043d\u0435\u0439 \u043a\u043d\u043e\u043f\u043a\u0435", true);
    final BoolSetting friends = this.bool("notify_friends", "\u0414\u0440\u0443\u0433 \u0437\u0430\u0448\u0451\u043b \u0432 \u0441\u0435\u0442\u044c", true);
    final BoolSetting messages = this.bool("notify_messages", "\u041d\u043e\u0432\u044b\u0435 \u0441\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u044f", true);
    final BoolSetting party = this.bool("notify_party", "\u041f\u0440\u0438\u0433\u043b\u0430\u0448\u0435\u043d\u0438\u044f \u0432 \u0433\u0440\u0443\u043f\u043f\u0443", true);
    final BoolSetting sound = this.bool("notify_sound", "\u0417\u0432\u0443\u043a \u0443\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u0439", false);

    @Subscribe
    void tick(TickEvent event) {
        Hub.session(event.game.inWorld, event.now);
        Hud hud = HudHooks.hud();
        if (hud != null) {
            HubToasts.attach(hud.feed());
        }
    }

    @Override
    public boolean bindable() {
        return false;
    }

    @Override
    public void keyPressed(String optionId) {
        if ("key".equals(optionId) && Hub.modifierHeld()) {
            Hub.keyDown();
        }
    }

    @Override
    public void keyUp(String optionId) {
        if ("key".equals(optionId)) {
            Hub.keyUp();
        }
    }

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        if (context.preview) {
            return;
        }
        if (!context.hud.active("ping_marks")) {
            PingMarks.drawLive(context, screenWidth, screenHeight, Pings.client().life(), true);
        }
        Hub.drawHud(context.canvas, screenWidth, screenHeight, context.now);
    }
}

