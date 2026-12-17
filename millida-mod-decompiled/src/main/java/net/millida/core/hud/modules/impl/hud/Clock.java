/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="clock", name="\u0427\u0430\u0441\u044b", description="\u0412\u0440\u0435\u043c\u044f \u043d\u0430 \u043a\u043e\u043c\u043f\u044c\u044e\u0442\u0435\u0440\u0435", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.TOP_RIGHT}, x=-2, y=2)
public final class Clock
extends TextModule {
    private final BoolSetting seconds = this.bool("seconds", "\u0421\u0435\u043a\u0443\u043d\u0434\u044b", false);
    private final BoolSetting twelveHour = this.bool("twelve", "12-\u0447\u0430\u0441\u043e\u0432\u043e\u0439 \u0444\u043e\u0440\u043c\u0430\u0442", false);
    private final Map<String, SimpleDateFormat> formats = new HashMap<String, SimpleDateFormat>();

    @Override
    protected List<String> lines(HudContext context) {
        boolean twelve = (Boolean)this.twelveHour.get(context);
        String pattern = (twelve ? "h:mm" : "HH:mm") + ((Boolean)this.seconds.get(context) != false ? ":ss" : "") + (twelve ? " a" : "");
        SimpleDateFormat format = this.formats.get(pattern);
        if (format == null) {
            format = new SimpleDateFormat(pattern, Locale.ROOT);
            this.formats.put(pattern, format);
        }
        return Clock.one(format.format(new Date(context.now)));
    }
}

