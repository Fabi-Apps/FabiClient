/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="tnt_timer", name="\u0422\u0430\u0439\u043c\u0435\u0440 \u0434\u0438\u043d\u0430\u043c\u0438\u0442\u0430", description="\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u043e\u0441\u0442\u0430\u043b\u043e\u0441\u044c \u0434\u043e \u0432\u0437\u0440\u044b\u0432\u0430 \u043f\u043e\u0434\u043e\u0436\u0436\u0451\u043d\u043d\u043e\u0433\u043e \u0434\u0438\u043d\u0430\u043c\u0438\u0442\u0430 \u0440\u044f\u0434\u043e\u043c", category=HudCategory.PVP, group=HudGroup.HUD, capability="tnt_timer", at={Anchor.CENTER}, x=0, y=-40)
public final class TntTimer
extends HudModule {
    private static final String TITLE = "hud.tnt.title";
    private static final int MAX_ROWS = 5;
    final BoolSetting header = this.bool("header", "\u0417\u0430\u0433\u043e\u043b\u043e\u0432\u043e\u043a", true);
    private final IntSetting radius = this.slider("radius", "\u0420\u0430\u0434\u0438\u0443\u0441", 4, 32, 2, 16, " \u0431\u043b.");

    private List<HudSnapshot.Tnt> rows(HudContext context) {
        ArrayList<HudSnapshot.Tnt> out = new ArrayList<HudSnapshot.Tnt>();
        int within = (Integer)this.radius.get(context);
        for (HudSnapshot.Tnt tnt : context.game.tnt) {
            if (!(tnt.distance <= (double)within)) continue;
            out.add(tnt);
        }
        Collections.sort(out, new Comparator<HudSnapshot.Tnt>(){

            @Override
            public int compare(HudSnapshot.Tnt a, HudSnapshot.Tnt b) {
                return a.fuse - b.fuse;
            }
        });
        return out.size() > 5 ? out.subList(0, 5) : out;
    }

    private static String distance(HudSnapshot.Tnt tnt) {
        return Lang.tr("hud.blocks", Math.round(tnt.distance));
    }

    @Override
    public boolean visible(HudContext context) {
        return !this.rows(context).isEmpty();
    }

    @Override
    public int[] measure(HudContext context) {
        List<HudSnapshot.Tnt> rows = this.rows(context);
        int widest = 0;
        for (HudSnapshot.Tnt tnt : rows) {
            widest = Math.max(widest, 9 + context.width("TNT " + TntTimer.distance(tnt)) + 8 + context.width(Plates.seconds((long)tnt.fuse * 50L)));
        }
        return new int[]{Plates.width(context, Lang.tr(TITLE), widest), Plates.height(context, rows.size())};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        Plates.plate(context, width, height, 57780, Lang.tr(TITLE));
        List<HudSnapshot.Tnt> rows = this.rows(context);
        for (int i = 0; i < rows.size(); ++i) {
            HudSnapshot.Tnt tnt = rows.get(i);
            int y = Plates.rowY(context, i);
            int danger = tnt.fuse < 20 ? -38050 : (tnt.fuse < 40 ? -11170 : context.style.textColor);
            context.theme.meter(context.canvas, 5, y + 3, 6, 6, 1.0f, -2412753);
            context.text("TNT", 14, Plates.textY(y));
            context.text(" " + TntTimer.distance(tnt), 14 + context.width("TNT"), Plates.textY(y), Plates.muted(context));
            Plates.right(context, Plates.seconds((long)tnt.fuse * 50L), width, y, danger);
        }
    }
}

