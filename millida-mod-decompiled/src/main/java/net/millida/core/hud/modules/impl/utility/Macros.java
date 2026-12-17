/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.EntryList;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.play.MacroRunner;
import net.millida.core.hud.play.MacroScript;
import net.millida.core.hud.setting.EntriesSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="macros", name="\u041c\u0430\u043a\u0440\u043e\u0441\u044b", description="\u0426\u0435\u043f\u043e\u0447\u043a\u0430 \u0441\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u0439, \u043a\u043e\u043c\u0430\u043d\u0434 \u0438 \u0434\u0435\u0439\u0441\u0442\u0432\u0438\u0439 \u043f\u043e \u043a\u043b\u0430\u0432\u0438\u0448\u0435: \u0448\u0430\u0433 \u043d\u0430 \u0441\u0442\u0440\u043e\u043a\u0443, \u043f\u0430\u0443\u0437\u0430 \u043c\u0435\u0436\u0434\u0443 \u043d\u0438\u043c\u0438 \u2014 wait 2", category=HudCategory.CHAT, group=HudGroup.UTILITIES, capability="macros")
public final class Macros
extends HudModule {
    final EntriesSetting list = this.entries("list", "\u041c\u0430\u043a\u0440\u043e\u0441\u044b", "\u041c\u0430\u043a\u0440\u043e\u0441", "macro.help", 50, 6, HudOption.Field.key("key", "\u041a\u043b\u0430\u0432\u0438\u0448\u0430", "key"), HudOption.Field.line("name", "\u041d\u0430\u0437\u0432\u0430\u043d\u0438\u0435", 32, "name"), HudOption.Field.lines("steps", "\u0428\u0430\u0433\u0438, \u043f\u043e \u043e\u0434\u043d\u043e\u043c\u0443 \u043d\u0430 \u0441\u0442\u0440\u043e\u043a\u0443", 1024, "script"));

    @Override
    public void entryKeyPressed(String optionId, int entry) {
        if (!"list".equals(optionId)) {
            return;
        }
        EntryList macros = (EntryList)this.list.get();
        if (entry < 0 || entry >= macros.size()) {
            return;
        }
        HudOption.Entries option = this.list.entries();
        MacroRunner.client().press(entry, macros.get(entry, option.field("name")), macros.get(entry, option.field("steps")), System.currentTimeMillis());
    }

    @Override
    public String entryProblem(String optionId, EntryList entries, int entry) {
        if (!"list".equals(optionId)) {
            return null;
        }
        String steps = entries.get(entry, this.list.entries().field("steps"));
        if (steps.trim().isEmpty()) {
            return null;
        }
        MacroScript script = MacroScript.parse(steps);
        return script.runnable() ? null : Lang.tr(script.problem.key, script.at);
    }
}

