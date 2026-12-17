/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="light_entities", name="\u041b\u0451\u0433\u043a\u0438\u0435 \u0441\u0443\u0449\u043d\u043e\u0441\u0442\u0438", description="\u0423\u0431\u0438\u0440\u0430\u0435\u0442 \u0442\u043e, \u0447\u0442\u043e \u0435\u0441\u0442 \u043a\u0430\u0434\u0440\u044b \u043d\u0430 \u0444\u0435\u0440\u043c\u0430\u0445 \u0438 \u0441\u043f\u0430\u0432\u043d\u0430\u0445: \u0441\u0442\u043e\u0439\u043a\u0438, \u0440\u0430\u043c\u043a\u0438, \u043a\u0430\u0440\u0442\u0438\u043d\u044b, \u043e\u043f\u044b\u0442, \u043f\u0430\u0434\u0430\u044e\u0449\u0438\u0435 \u0431\u043b\u043e\u043a\u0438, \u0441\u0442\u0440\u0435\u043b\u044b \u0432 \u0441\u0442\u0435\u043d\u0430\u0445", category=HudCategory.VISUAL, group=HudGroup.OPTIMIZATION, capability="light_entities")
public final class LightEntities
extends HudModule {
    final BoolSetting frames = this.bool("frames", "\u0420\u0430\u043c\u043a\u0438 \u0438 \u043a\u0430\u0440\u0442\u0438\u043d\u044b \u0442\u043e\u043b\u044c\u043a\u043e \u0432\u0431\u043b\u0438\u0437\u0438", true);
    final IntSetting framesDistance = this.slider("framesDistance", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0440\u0430\u043c\u043e\u043a \u0438 \u043a\u0430\u0440\u0442\u0438\u043d", 8, 64, 8, 24, " \u0431\u043b.");
    final BoolSetting items = this.bool("items", "\u041f\u0440\u0435\u0434\u043c\u0435\u0442\u044b \u043d\u0430 \u0437\u0435\u043c\u043b\u0435 \u0442\u043e\u043b\u044c\u043a\u043e \u0432\u0431\u043b\u0438\u0437\u0438", true);
    final IntSetting itemsDistance = this.slider("itemsDistance", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u0432", 8, 64, 8, 24, " \u0431\u043b.");
    final BoolSetting armorStands = this.bool("armorStands", "\u0421\u043a\u0440\u044b\u0442\u044c \u0441\u0442\u043e\u0439\u043a\u0438 \u0434\u043b\u044f \u0431\u0440\u043e\u043d\u0438", false);
    final BoolSetting orbs = this.bool("orbs", "\u0421\u043a\u0440\u044b\u0442\u044c \u0448\u0430\u0440\u0438\u043a\u0438 \u043e\u043f\u044b\u0442\u0430", false);
    final BoolSetting falling = this.bool("falling", "\u0421\u043a\u0440\u044b\u0442\u044c \u043f\u0430\u0434\u0430\u044e\u0449\u0438\u0439 \u043f\u0435\u0441\u043e\u043a \u0438 \u0433\u0440\u0430\u0432\u0438\u0439", false);
    final BoolSetting arrows = this.bool("arrows", "\u0421\u043a\u0440\u044b\u0442\u044c \u0441\u0442\u0440\u0435\u043b\u044b, \u0437\u0430\u0441\u0442\u0440\u044f\u0432\u0448\u0438\u0435 \u0432 \u0431\u043b\u043e\u043a\u0430\u0445", true);
    final BoolSetting bodyArrows = this.bool("bodyArrows", "\u0421\u043a\u0440\u044b\u0442\u044c \u0441\u0442\u0440\u0435\u043b\u044b, \u0437\u0430\u0441\u0442\u0440\u044f\u0432\u0448\u0438\u0435 \u0432 \u0438\u0433\u0440\u043e\u043a\u0430\u0445", false);
    final BoolSetting mobNames = this.bool("mobNames", "\u041d\u0438\u043a\u0438 \u043c\u043e\u0431\u043e\u0432 \u0442\u043e\u043b\u044c\u043a\u043e \u0432\u0431\u043b\u0438\u0437\u0438", false);
    final IntSetting mobNamesDistance = this.slider("mobNamesDistance", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u043d\u0438\u043a\u043e\u0432 \u043c\u043e\u0431\u043e\u0432", 8, 64, 8, 24, " \u0431\u043b.");

    public LightEntities() {
        this.framesDistance.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)LightEntities.this.frames.get();
            }
        });
        this.itemsDistance.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)LightEntities.this.items.get();
            }
        });
        this.mobNamesDistance.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)LightEntities.this.mobNames.get();
            }
        });
    }
}

