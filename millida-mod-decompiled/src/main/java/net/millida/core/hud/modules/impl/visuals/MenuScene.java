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
import net.millida.core.hud.visual.scene.SceneQuality;
import net.millida.core.hud.visual.scene.SceneStyle;

@ModuleInfo(id="menu_scene", name="\u0416\u0438\u0432\u043e\u0435 \u043c\u0435\u043d\u044e", description="\u041e\u0431\u044a\u0451\u043c\u043d\u0430\u044f \u0441\u0446\u0435\u043d\u0430 \u0437\u0430 \u0433\u043b\u0430\u0432\u043d\u044b\u043c \u043c\u0435\u043d\u044e, \u043a\u0430\u043c\u0435\u0440\u0430 \u043f\u043b\u044b\u0432\u0451\u0442 \u043c\u0435\u0436\u0434\u0443 \u044d\u043a\u0440\u0430\u043d\u0430\u043c\u0438", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="menu_scene", enabled=true)
public final class MenuScene
extends HudModule {
    public static final String DEFAULTED = "defaulted";
    final ModeSetting<SceneStyle> style = this.mode("style", "\u0421\u0442\u0438\u043b\u044c", SceneStyle.class, SceneStyle.CAVE);
    final ModeSetting<SceneQuality> quality = this.mode("quality", "\u041a\u0430\u0447\u0435\u0441\u0442\u0432\u043e", SceneQuality.class, SceneQuality.MEDIUM);
    final IntSetting idleFps = this.slider("idle_fps", "\u041a\u0430\u0434\u0440\u043e\u0432 \u0432 \u043f\u043e\u043a\u043e\u0435", 5, 30, 5, 15, "FPS");
    final BoolSetting parallax = this.bool("parallax", "\u041e\u0442\u043a\u043b\u0438\u043a \u043d\u0430 \u043c\u044b\u0448\u044c", true);
    final BoolSetting worldServers = this.bool("world_servers", "\u0417\u0430\u043f\u043e\u043c\u0438\u043d\u0430\u0442\u044c \u0441\u0435\u0440\u0432\u0435\u0440\u044b", false);
    final BoolSetting defaulted = this.bool("defaulted", "\u0416\u0438\u0432\u043e\u0435 \u043c\u0435\u043d\u044e \u043f\u043e \u0443\u043c\u043e\u043b\u0447\u0430\u043d\u0438\u044e", true);

    public MenuScene() {
        this.worldServers.visibleWhen(() -> this.style.get() == SceneStyle.WORLD);
        this.defaulted.visibleWhen(() -> Boolean.FALSE);
    }
}

