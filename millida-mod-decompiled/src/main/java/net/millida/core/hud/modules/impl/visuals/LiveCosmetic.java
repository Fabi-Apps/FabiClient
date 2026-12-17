/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="live_cosmetics", name="\u0416\u0438\u0432\u0430\u044f \u043a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0430", description="\u041f\u0438\u0442\u043e\u043c\u0446\u044b \u0445\u043e\u0434\u044f\u0442 \u0440\u044f\u0434\u043e\u043c \u0438 \u0441\u043f\u044f\u0442, \u043a\u0440\u044b\u043b\u044c\u044f \u043c\u0430\u0448\u0443\u0442, \u0440\u044e\u043a\u0437\u0430\u043a \u043a\u0430\u0447\u0430\u0435\u0442\u0441\u044f, \u0445\u0432\u043e\u0441\u0442\u044b \u0438 \u0448\u0430\u0440\u0444\u044b \u043d\u0430 \u0442\u043a\u0430\u043d\u0438", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="")
public final class LiveCosmetic
extends Visual {
    final ChoiceSetting petPlace = this.choice("petPlace", "\u041f\u0438\u0442\u043e\u043c\u0435\u0446", "near", "near", "\u0425\u043e\u0434\u0438\u0442 \u0440\u044f\u0434\u043e\u043c", "head", "\u041d\u0430 \u0433\u043e\u043b\u043e\u0432\u0435");
    final ChoiceSetting petSide = this.choice("petSide", "\u0421\u0442\u043e\u0440\u043e\u043d\u0430 \u043f\u0438\u0442\u043e\u043c\u0446\u0430", "right", "right", "\u0421\u043f\u0440\u0430\u0432\u0430", "left", "\u0421\u043b\u0435\u0432\u0430");
    final BoolSetting petSleep = this.bool("petSleep", "\u0417\u0430\u0441\u044b\u043f\u0430\u0435\u0442, \u043f\u043e\u043a\u0430 \u0432\u044b \u0441\u0442\u043e\u0438\u0442\u0435", true);
    final IntSetting afk = this.slider("afk", "\u0423\u0441\u043d\u0443\u0442\u044c \u0447\u0435\u0440\u0435\u0437", 10, 120, 5, 30, " \u0441");
    final BoolSetting petDash = this.bool("petDash", "\u0411\u0435\u0436\u0438\u0442 \u043a \u0446\u0435\u043b\u0438 \u043f\u0440\u0438 \u0443\u0434\u0430\u0440\u0435", true);
    final BoolSetting wings = this.bool("wings", "\u041a\u0440\u044b\u043b\u044c\u044f \u043c\u0430\u0448\u0443\u0442 \u043d\u0430 \u0445\u043e\u0434\u0443", true);
    final BoolSetting backpack = this.bool("backpack", "\u0420\u044e\u043a\u0437\u0430\u043a \u043a\u0430\u0447\u0430\u0435\u0442\u0441\u044f", true);
    final BoolSetting stateClips = this.bool("stateClips", "\u0410\u043d\u0438\u043c\u0430\u0446\u0438\u0438 \u0432\u0435\u0449\u0435\u0439 \u043f\u043e \u0445\u043e\u0434\u044c\u0431\u0435 \u0438 \u043f\u043e\u043b\u0451\u0442\u0443", true);
    final ChoiceSetting physics = this.choice("physics", "\u0425\u0432\u043e\u0441\u0442\u044b \u0438 \u0448\u0430\u0440\u0444\u044b", "cloth", "off", "\u041a\u0430\u043a \u043d\u0430\u0440\u0438\u0441\u043e\u0432\u0430\u043d\u044b", "cloth", "\u0424\u0438\u0437\u0438\u043a\u0430 \u0442\u043a\u0430\u043d\u0438").plus("cloth");
    final ChoiceSetting pulse = this.choice("pulse", "\u041f\u0443\u043b\u044c\u0441 \u043f\u043e\u0434 \u043c\u0443\u0437\u044b\u043a\u0443", "off", "off", "\u0412\u044b\u043a\u043b\u044e\u0447\u0435\u043d", "music", "\u0412 \u0442\u0430\u043a\u0442 \u0442\u0440\u0435\u043a\u0443 \u043e\u0441\u0442\u0440\u043e\u0432\u0430").plus("music");
    final IntSetting emoteOwn = this.slider("emoteOwn", "\u0417\u0432\u0443\u043a \u0441\u0432\u043e\u0438\u0445 \u044d\u043c\u043e\u0446\u0438\u0439", 0, 100, 5, 80, "%");
    final IntSetting emoteOthers = this.slider("emoteOthers", "\u0417\u0432\u0443\u043a \u0447\u0443\u0436\u0438\u0445 \u044d\u043c\u043e\u0446\u0438\u0439", 0, 100, 5, 60, "%");

    public LiveCosmetic() {
        Callable<Boolean> walking = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return "near".equals(LiveCosmetic.this.petPlace.get());
            }
        };
        this.petSide.visibleWhen(walking);
        this.petSleep.visibleWhen(walking);
        this.petDash.visibleWhen(walking);
        this.afk.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return "near".equals(LiveCosmetic.this.petPlace.get()) && (Boolean)LiveCosmetic.this.petSleep.get() != false;
            }
        });
    }
}

