/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.visual.loading.LoadingBackdrop;
import net.millida.core.hud.visual.loading.LoadingStyle;

@ModuleInfo(id="loading_screen", name="\u0410\u043d\u0438\u043c\u0438\u0440\u043e\u0432\u0430\u043d\u043d\u0430\u044f \u0437\u0430\u0433\u0440\u0443\u0437\u043a\u0430", description="\u041f\u043b\u0430\u0432\u043d\u0430\u044f \u0430\u043d\u0438\u043c\u0430\u0446\u0438\u044f \u043b\u043e\u0433\u043e\u0442\u0438\u043f\u0430 \u0438 \u043f\u043e\u043b\u043e\u0441\u044b \u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435 \u0437\u0430\u0433\u0440\u0443\u0437\u043a\u0438 \u0438\u0433\u0440\u044b \u0438 \u0440\u0435\u0441\u0443\u0440\u0441\u043e\u0432", category=HudCategory.VISUAL, group=HudGroup.VISUALS, enabled=true, capability="loading_screen")
public final class LoadingScreen
extends HudModule {
    public static final String BRANDED = "branded";
    final ModeSetting<LoadingStyle> style = this.mode("style", "\u0421\u0442\u0438\u043b\u044c", LoadingStyle.class, LoadingStyle.LOGO);
    final ModeSetting<LoadingBackdrop> backdrop = this.mode("backdrop", "\u0424\u043e\u043d", LoadingBackdrop.class, LoadingBackdrop.DARK);
    final IntSetting speed = this.slider("speed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u0430\u043d\u0438\u043c\u0430\u0446\u0438\u0438", 50, 200, 25, 100, "%");
    final BoolSetting progressBar = this.bool("progress_bar", "\u041f\u043e\u043b\u043e\u0441\u0430 \u0437\u0430\u0433\u0440\u0443\u0437\u043a\u0438", true);
    final BoolSetting sound = this.bool("sound", "\u0417\u0432\u0443\u043a", false);
    final IntSetting volume = this.slider("volume", "\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c", 0, 100, 5, 60, "%");
    final BoolSetting branded = this.bool("branded", "\u0417\u0430\u0441\u0442\u0430\u0432\u043a\u0430 FabiClient", true);

    public LoadingScreen() {
        this.volume.visibleWhen(() -> (Boolean)this.sound.get());
        this.branded.visibleWhen(() -> Boolean.FALSE);
    }
}

