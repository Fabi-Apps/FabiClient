/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="unfocused_fps", name="FPS \u0432 \u0444\u043e\u043d\u0435", description="\u041c\u0435\u043d\u044c\u0448\u0435 \u043a\u0430\u0434\u0440\u043e\u0432, \u043f\u043e\u043a\u0430 \u043e\u043a\u043d\u043e \u0438\u0433\u0440\u044b \u043d\u0435 \u0432 \u0444\u043e\u043a\u0443\u0441\u0435 \u0438\u043b\u0438 \u043e\u0442\u043a\u0440\u044b\u0442\u043e \u043c\u0435\u043d\u044e: \u043d\u043e\u0443\u0442\u0431\u0443\u043a \u043d\u0435 \u0433\u0440\u0435\u0435\u0442\u0441\u044f \u0438 \u0432 \u0438\u0433\u0440\u0435 FPS \u0432\u044b\u0448\u0435", category=HudCategory.INFO, group=HudGroup.OPTIMIZATION, capability="unfocused_fps")
public final class UnfocusedFps
extends HudModule {
    final IntSetting limit = this.slider("limit", "\u041b\u0438\u043c\u0438\u0442 FPS", 5, 60, 5, 15, "");
    final BoolSetting mute = this.bool("mute", "\u0417\u0430\u0433\u043b\u0443\u0448\u0430\u0442\u044c \u0437\u0432\u0443\u043a", false);
    final IntSetting volume = this.slider("volume", "\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c \u0432 \u0444\u043e\u043d\u0435", 0, 90, 10, 0, "%");
    final BoolSetting menus = this.bool("menus", "\u041c\u0435\u043d\u044c\u0448\u0435 \u043a\u0430\u0434\u0440\u043e\u0432 \u0432 \u043c\u0435\u043d\u044e \u0438 \u0441\u0443\u043d\u0434\u0443\u043a\u0430\u0445", false);
    final IntSetting menuLimit = this.slider("menuLimit", "\u041b\u0438\u043c\u0438\u0442 FPS \u0432 \u043c\u0435\u043d\u044e", 30, 120, 10, 60, "");
    final BoolSetting battery = this.bool("battery", "\u041c\u0435\u043d\u044c\u0448\u0435 \u043a\u0430\u0434\u0440\u043e\u0432 \u043d\u0430 \u0431\u0430\u0442\u0430\u0440\u0435\u0435", false);
    final IntSetting batteryLimit = this.slider("batteryLimit", "\u041b\u0438\u043c\u0438\u0442 FPS \u043d\u0430 \u0431\u0430\u0442\u0430\u0440\u0435\u0435", 10, 60, 5, 30, "");

    public UnfocusedFps() {
        this.volume.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return UnfocusedFps.this.mute.on();
            }
        });
        this.batteryLimit.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return UnfocusedFps.this.battery.on();
            }
        });
        final Callable<Boolean> here = HudHooks.whenProvided("optimization.deep");
        this.menus.visibleWhen(here);
        this.menuLimit.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() throws Exception {
                return (Boolean)here.call() != false && (Boolean)UnfocusedFps.this.menus.get() != false;
            }
        });
    }
}

