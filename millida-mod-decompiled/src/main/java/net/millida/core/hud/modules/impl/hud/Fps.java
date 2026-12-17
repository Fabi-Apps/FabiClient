/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.visual.FrameBoost;

@ModuleInfo(id="fps", name="FPS", description="\u041a\u0430\u0434\u0440\u044b \u0432 \u0441\u0435\u043a\u0443\u043d\u0434\u0443", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.TOP_LEFT}, x=2, y=2)
public final class Fps
extends TextModule {
    private final BoolSetting label = this.bool("label", "\u041f\u043e\u0434\u043f\u0438\u0441\u044c", true);

    @Override
    protected List<String> lines(HudContext context) {
        int shown = FrameBoost.shownPerSecond();
        int fps = context.preview && context.hud.fps() < 0 ? 144 : (shown > 0 ? shown : context.hud.fps());
        String value = fps < 0 ? "\u2014" : String.valueOf(fps);
        return Fps.one((Boolean)this.label.get(context) != false ? value + " FPS" : value);
    }
}

