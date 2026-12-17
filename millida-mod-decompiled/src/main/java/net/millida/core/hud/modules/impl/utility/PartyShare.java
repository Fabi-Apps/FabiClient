/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.view.PartyPlates;
import net.millida.core.i18n.Lang;
import net.millida.core.party.PartyFollow;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointService;

@ModuleInfo(id="party", name="\u041f\u0430\u0442\u0438", description="\u041a\u043e\u043e\u0440\u0434\u0438\u043d\u0430\u0442\u044b, \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c \u0438 \u043c\u0435\u0442\u043a\u0438 \u0434\u043b\u044f \u0434\u0440\u0443\u0437\u0435\u0439 \u0432 \u0432\u0430\u0448\u0435\u0439 \u043f\u0430\u0442\u0438", category=HudCategory.CHAT, group=HudGroup.UTILITIES, enabled=true)
public final class PartyShare
extends HudModule {
    private static final List<String> PARTS = Collections.unmodifiableList(Arrays.asList("party_coords", "party_inventory", "party_marks"));
    private static final int PLATE = -1726605544;
    private static final int PAD = 3;
    private static final int BANNER_TOP = 36;
    final BoolSetting coords = this.bool("shareCoords", "\u0414\u0435\u043b\u0438\u0442\u044c\u0441\u044f \u043a\u043e\u043e\u0440\u0434\u0438\u043d\u0430\u0442\u0430\u043c\u0438", true);
    final BoolSetting inventory = this.bool("shareInventory", "\u0414\u0435\u043b\u0438\u0442\u044c\u0441\u044f \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0451\u043c", true);
    final BoolSetting marks = this.bool("shareMarks", "\u0414\u0435\u043b\u0438\u0442\u044c\u0441\u044f \u043c\u0435\u0442\u043a\u0430\u043c\u0438", true);
    final BoolSetting showMarks = this.bool("showMarks", "\u041c\u0435\u0442\u043a\u0438 \u043f\u0430\u0442\u0438 \u0432 \u043c\u0438\u0440\u0435", true);
    final BoolSetting follow = this.bool("followLeader", "\u0418\u0434\u0442\u0438 \u0437\u0430 \u043b\u0438\u0434\u0435\u0440\u043e\u043c \u043d\u0430 \u0434\u0440\u0443\u0433\u043e\u0439 \u0441\u0435\u0440\u0432\u0435\u0440", false);
    final BoolSetting mates = this.bool("mates", "\u0422\u0438\u043c\u043c\u0435\u0439\u0442\u044b \u0432 \u043c\u0438\u0440\u0435", true);
    final BoolSetting mateHearts = this.bool("mateHearts", "\u0421\u0435\u0440\u0434\u0446\u0430 \u0442\u0438\u043c\u043c\u0435\u0439\u0442\u043e\u0432", true);
    final BoolSetting mateArmor = this.bool("mateArmor", "\u041f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u044c \u0431\u0440\u043e\u043d\u0438 \u0442\u0438\u043c\u043c\u0435\u0439\u0442\u043e\u0432", true);
    final BoolSetting mateCooldowns = this.bool("mateCooldowns", "\u041e\u0442\u043a\u0430\u0442\u044b \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u0432 \u0442\u0438\u043c\u043c\u0435\u0439\u0442\u043e\u0432", true);
    final IntSetting mateSize = this.slider("mateSize", "\u0420\u0430\u0437\u043c\u0435\u0440 \u0443 \u0442\u0438\u043c\u043c\u0435\u0439\u0442\u043e\u0432", 50, 150, 10, 100, "%");
    final IntSetting mateRange = this.slider("mateRange", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u043f\u043e\u043a\u0430\u0437\u0430 \u0442\u0438\u043c\u043c\u0435\u0439\u0442\u043e\u0432", 8, 64, 4, 32, " \u0431\u043b.");
    final BoolSetting pausePanel = this.bool("pausePanel", "\u0413\u0440\u0443\u043f\u043f\u0430 \u0432 \u043c\u0435\u043d\u044e \u043f\u0430\u0443\u0437\u044b", true);
    private final PartyPlates plates = new PartyPlates();

    public PartyShare() {
        Callable<Boolean> whenMates = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)PartyShare.this.mates.get();
            }
        };
        this.mateHearts.visibleWhen(whenMates);
        this.mateArmor.visibleWhen(whenMates);
        this.mateCooldowns.visibleWhen(whenMates);
        this.mateSize.visibleWhen(whenMates);
        this.mateRange.visibleWhen(whenMates);
        this.follow.visibleWhen(HudHooks.whenProvided("party.follow"));
    }

    @Override
    public boolean bindable() {
        return false;
    }

    @Override
    public List<String> parts() {
        return PARTS;
    }

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        if (context.preview) {
            return;
        }
        PartyShare.followBanner(context, screenWidth);
        if (context.game.screenOpen) {
            return;
        }
        if (((Boolean)this.mates.get(context)).booleanValue()) {
            this.plates.draw(context, screenWidth, screenHeight, (Boolean)this.mateHearts.get(context), (Boolean)this.mateArmor.get(context), (Boolean)this.mateCooldowns.get(context), (float)((Integer)this.mateSize.get(context)).intValue() / 100.0f, (Integer)this.mateRange.get(context));
        } else {
            this.plates.clear();
        }
        for (WaypointService.Marker marker : WaypointService.layerMarkers(WaypointHooks.layerMarks(), context.game, WaypointHooks.frame(), WaypointHooks.fov(), screenWidth, screenHeight)) {
            String label = marker.mark.name + "  " + Lang.tr("hud.blocks", Math.round(marker.distance));
            int width = context.width(label) + 8;
            int left = marker.x - width / 2 - 3;
            int top = marker.y - 12;
            context.canvas.fill(left, top, left + width + 6, top + 13, -1726605544);
            context.canvas.fill(left + 3, top + 4, left + 3 + 5, top + 9, marker.mark.color);
            context.text(label, left + 3 + 8, top + 3, -1183762);
            context.canvas.fill(marker.x - 1, marker.y - 1, marker.x + 1, marker.y + 1, marker.mark.color);
        }
    }

    private static void followBanner(HudContext context, int screenWidth) {
        String server = PartyFollow.client().pending();
        if (server == null) {
            return;
        }
        String title = Lang.tr("party.follow.banner", server, PartyFollow.client().secondsLeft(context.now));
        String hint = Lang.tr("party.follow.stay");
        int width = Math.max(context.width(title), context.width(hint)) + 12;
        int left = (screenWidth - width) / 2;
        int top = 36;
        context.canvas.fill(left, top, left + width, top + 26, -1726605544);
        context.text(title, left + 6, top + 4, -1183762);
        context.text(hint, left + 6, top + 15, -5723223);
    }
}

