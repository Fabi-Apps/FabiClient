/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="waila", name="\u0427\u0442\u043e \u043f\u043e\u0434 \u043f\u0440\u0438\u0446\u0435\u043b\u043e\u043c", description="\u0411\u043b\u043e\u043a \u0438\u043b\u0438 \u0441\u0443\u0449\u0435\u0441\u0442\u0432\u043e \u043f\u043e\u0434 \u043f\u0435\u0440\u0435\u043a\u0440\u0435\u0441\u0442\u0438\u0435\u043c \u0438 \u0435\u0433\u043e \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u0435; \u0442\u043e\u043b\u044c\u043a\u043e \u0442\u043e, \u0447\u0442\u043e \u0432\u0438\u0434\u043d\u043e \u0438 \u0442\u0430\u043a", category=HudCategory.INFO, group=HudGroup.HUD, capability="waila", at={Anchor.TOP_CENTER}, x=0, y=24)
public final class Waila
extends HudModule {
    private static final int ICON = 16;
    private final BoolSetting blocks = this.bool("blocks", "\u0411\u043b\u043e\u043a\u0438", true);
    private final BoolSetting creatures = this.bool("creatures", "\u0421\u0443\u0449\u0435\u0441\u0442\u0432\u0430", true);
    private final BoolSetting health = this.bool("health", "\u0417\u0434\u043e\u0440\u043e\u0432\u044c\u0435 \u0441\u0443\u0449\u0435\u0441\u0442\u0432", true);
    private final BoolSetting icon = this.bool("icon", "\u0417\u043d\u0430\u0447\u043e\u043a \u0431\u043b\u043e\u043a\u0430", true);

    private HudSnapshot.Look look(HudContext context) {
        HudSnapshot.Look look = context.game.look;
        if (look == null) {
            return context.preview ? new HudSnapshot.Look(Lang.tr("preview.entity.zombie"), null, true, 14.0f, 20.0f) : null;
        }
        if (look.living ? (Boolean)this.creatures.get(context) == false : (Boolean)this.blocks.get(context) == false) {
            return null;
        }
        return look;
    }

    private List<String> lines(HudContext context, HudSnapshot.Look look) {
        ArrayList<String> out = new ArrayList<String>();
        out.add(look.name);
        if (look.living && ((Boolean)this.health.get(context)).booleanValue()) {
            out.add(Lang.tr("hud.waila.health", String.format(Locale.ROOT, "%.0f / %.0f", Math.ceil(look.health), Float.valueOf(look.maxHealth))));
        }
        return out;
    }

    private boolean iconShown(HudContext context, HudSnapshot.Look look) {
        return (Boolean)this.icon.get(context) != false && !look.living && look.stack != null;
    }

    @Override
    public boolean visible(HudContext context) {
        return this.look(context) != null;
    }

    @Override
    public int[] measure(HudContext context) {
        HudSnapshot.Look look = this.look(context);
        if (look == null) {
            return new int[]{1, 1};
        }
        int pad = context.theme.padding();
        int width = 0;
        List<String> lines = this.lines(context, look);
        for (String line : lines) {
            width = Math.max(width, context.width(line));
        }
        int textHeight = lines.size() * 10 - 1;
        boolean withIcon = this.iconShown(context, look);
        int height = withIcon ? Math.max(16, textHeight) : textHeight;
        return new int[]{pad * 2 + (withIcon ? 19 : 0) + width, pad * 2 + height};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        int pad;
        HudSnapshot.Look look = this.look(context);
        if (look == null) {
            return;
        }
        context.theme.modulePlate(context.canvas, 0, 0, width, height, context.style);
        int x = pad = context.theme.padding();
        if (this.iconShown(context, look)) {
            Plates.item(context, look.stack, look.name, x, (height - 16) / 2, 16);
            x += 19;
        }
        List<String> lines = this.lines(context, look);
        int y = (height - (lines.size() * 10 - 1)) / 2;
        for (String line : lines) {
            context.text(line, x, y);
            y += 10;
        }
    }
}

