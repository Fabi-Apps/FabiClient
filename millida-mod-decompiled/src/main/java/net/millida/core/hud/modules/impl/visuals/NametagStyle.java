/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="nametag_style", name="\u0421\u0442\u0438\u043b\u044c \u043d\u0438\u043a\u043e\u0432", description="\u0412\u0438\u0434 \u043d\u0438\u043a\u043e\u0432 \u043d\u0430\u0434 \u0438\u0433\u0440\u043e\u043a\u0430\u043c\u0438", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="nametag_style")
public final class NametagStyle
extends HudModule {
    final BoolSetting background = this.bool("background", "\u0424\u043e\u043d", true);
    final IntSetting opacity = this.slider("opacity", "\u041f\u043b\u043e\u0442\u043d\u043e\u0441\u0442\u044c \u0444\u043e\u043d\u0430", 0, 100, 5, 25, "%");
    final BoolSetting shadow = this.bool("shadow", "\u0422\u0435\u043d\u044c", true);
    final IntSetting scale = this.slider("scale", "\u0420\u0430\u0437\u043c\u0435\u0440", 50, 200, 5, 100, "%");
    final IntSetting far = this.slider("far", "\u0420\u043e\u0441\u0442 \u0432\u0434\u0430\u043b\u0438", 100, 300, 10, 100, "%");

    public NametagStyle() {
        this.opacity.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)NametagStyle.this.background.get();
            }
        });
    }
}

