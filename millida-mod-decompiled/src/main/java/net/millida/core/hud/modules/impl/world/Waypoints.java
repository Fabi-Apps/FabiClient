/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.world;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.i18n.Lang;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointService;

@ModuleInfo(id="waypoints", name="\u041c\u0435\u0442\u043a\u0438", description="\u0421\u0432\u043e\u0438 \u0442\u043e\u0447\u043a\u0438, \u0442\u043e\u0447\u043a\u0430 \u0441\u043c\u0435\u0440\u0442\u0438 \u0438 \u0432\u0445\u043e\u0434\u0430 \u0441 \u0440\u0430\u0441\u0441\u0442\u043e\u044f\u043d\u0438\u0435\u043c \u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435", category=HudCategory.INFO, group=HudGroup.UTILITIES, enabled=false)
public final class Waypoints
extends HudModule {
    private static final int PLATE = -1726605544;
    private static final int PAD = 3;
    final BoolSetting labels = this.bool("labels", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435", true);
    final BoolSetting beams = this.bool("beams", "\u041b\u0443\u0447 \u0432 \u043c\u0438\u0440\u0435", true);
    private final BoolSetting distance = this.bool("distance", "\u0420\u0430\u0441\u0441\u0442\u043e\u044f\u043d\u0438\u0435", true);
    final BoolSetting deaths = this.bool("deaths", "\u041c\u0435\u0442\u043a\u0430 \u0441\u043c\u0435\u0440\u0442\u0438", false);
    final IntSetting keepDeaths = this.slider("keepDeaths", "\u0425\u0440\u0430\u043d\u0438\u0442\u044c \u0441\u043c\u0435\u0440\u0442\u0435\u0439", 1, 10, 1, 3, "");
    final BoolSetting entry = this.bool("entry", "\u041c\u0435\u0442\u043a\u0430 \u0442\u043e\u0447\u043a\u0438 \u0432\u0445\u043e\u0434\u0430", false);
    final IntSetting range = this.slider("range", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 0, 10000, 250, 0, " \u0431\u043b.");

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        WaypointService service = WaypointHooks.service();
        if (service == null || context.game.screenOpen && !context.preview) {
            return;
        }
        boolean withDistance = (Boolean)this.distance.get(context);
        for (WaypointService.Marker marker : service.markers(context.game, WaypointHooks.frame(), WaypointHooks.fov(), screenWidth, screenHeight)) {
            String label = withDistance ? marker.mark.name + "  " + Lang.tr("hud.blocks", Math.round(marker.distance)) : marker.mark.name;
            int width = context.width(label) + 8;
            int left = marker.x - width / 2 - 3;
            int top = marker.y - 12;
            context.canvas.fill(left, top, left + width + 6, top + 13, -1726605544);
            context.canvas.fill(left + 3, top + 4, left + 3 + 5, top + 9, marker.mark.color);
            context.text(label, left + 3 + 8, top + 3, -1183762);
            context.canvas.fill(marker.x - 1, marker.y - 1, marker.x + 1, marker.y + 1, marker.mark.color);
        }
    }
}

