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
import net.millida.core.hud.modules.impl.hud.Readouts;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="memory", name="\u041f\u0430\u043c\u044f\u0442\u044c", description="\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u043f\u0430\u043c\u044f\u0442\u0438 \u0437\u0430\u043d\u044f\u0442\u043e \u0438\u0433\u0440\u043e\u0439", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.TOP_RIGHT}, x=-2, y=16)
public final class Memory
extends TextModule {
    private final ModeSetting<Format> format = this.mode("format", "\u0412\u0438\u0434", Format.class, Format.PERCENT);
    private final BoolSetting label = this.bool("label", "\u041f\u043e\u0434\u043f\u0438\u0441\u044c", true);

    @Override
    protected List<String> lines(HudContext context) {
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        long max = runtime.maxMemory();
        String value = this.format.get(context) == Format.MB ? (used >> 20) + "/" + (max >> 20) + " " + Lang.tr("hud.memory.mb") : (max <= 0L ? "\u2014" : used * 100L / max + "%");
        return Memory.one(Readouts.labelled((Boolean)this.label.get(context), Lang.tr("hud.memory.label"), value));
    }

    static enum Format implements Labeled
    {
        PERCENT("\u041f\u0440\u043e\u0446\u0435\u043d\u0442\u044b"),
        MB("\u041c\u0435\u0433\u0430\u0431\u0430\u0439\u0442\u044b");

        private final String label;

        private Format(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

